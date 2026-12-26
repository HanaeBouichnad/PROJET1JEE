package org.sid.statementservice.services;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.sid.statementservice.dtos.StatementResponseDTO;
import org.sid.statementservice.entities.Statement;
import org.sid.statementservice.entities.StatementLine;
import org.sid.statementservice.mappers.StatementMapper;
import org.sid.statementservice.repositories.StatementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class StatementService {

    private static final Logger log = LoggerFactory.getLogger(StatementService.class);

    private final JobOperator jobOperator;
    private final Job monthlyStatementJob;
    private final StatementRepository statementRepository;
    private final StatementMapper statementMapper;

    public StatementService(JobOperator jobOperator, Job monthlyStatementJob,
                             StatementRepository statementRepository, StatementMapper statementMapper) {
        this.jobOperator = jobOperator;
        this.monthlyStatementJob = monthlyStatementJob;
        this.statementRepository = statementRepository;
        this.statementMapper = statementMapper;
    }

    //lance le job pour le mois demande ; chaque appel a un run.id different pour pouvoir relancer le meme mois
    public void generateMonthlyStatements(String month) {
        validateMonth(month);
        JobExecution execution;
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("month", month)
                    .addLong("run.id", System.currentTimeMillis())
                    .toJobParameters();
            execution = jobOperator.start(monthlyStatementJob, jobParameters);
        } catch (Exception e) {
            log.error("Echec du lancement de la generation des releves pour {}", month, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Echec du lancement de la generation des releves : " + e.getMessage(), e);
        }
        //jobOperator.start() ne lance pas d'exception si le job demarre puis echoue : il faut verifier le statut
        if (execution.getStatus() != BatchStatus.COMPLETED) {
            String cause = execution.getAllFailureExceptions().stream()
                    .findFirst()
                    .map(Throwable::getMessage)
                    .orElse(execution.getExitStatus().getExitDescription());
            log.error("Le job de generation des releves pour {} s'est termine avec le statut {} : {}", month, execution.getStatus(), cause,
                    execution.getAllFailureExceptions().stream().findFirst().orElse(null));
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "La generation des releves a echoue (" + execution.getStatus() + ") : " + cause);
        }
    }

    public List<StatementResponseDTO> getMine(String username) {
        return statementRepository.findByUsernameOrderByStatementMonthDesc(username).stream()
                .map(statementMapper::toStatementResponseDTO)
                .toList();
    }

    public List<StatementResponseDTO> getAll() {
        return statementRepository.findAllByOrderByStatementMonthDescAccountIdAsc().stream()
                .map(statementMapper::toStatementResponseDTO)
                .toList();
    }

    public StatementResponseDTO getById(Long id, String username, boolean isConseiller) {
        Statement statement = findAndCheckAccess(id, username, isConseiller);
        return statementMapper.toStatementResponseDTO(statement);
    }

    public byte[] generatePdf(Long id, String username, boolean isConseiller) {
        Statement statement = findAndCheckAccess(id, username, isConseiller);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            document.add(new Paragraph("Releve de compte - " + statement.getStatementMonth(), titleFont));
            document.add(new Paragraph("Compte : " + statement.getAccountId(), normalFont));
            document.add(new Paragraph("Client : " + (statement.getUsername() != null ? statement.getUsername() : "non identifie"), normalFont));
            document.add(new Paragraph(" "));

            document.add(new Paragraph(String.format("Solde d'ouverture : %.2f EUR", statement.getOpeningBalance()), normalFont));
            document.add(new Paragraph(String.format("Total des debits : %.2f EUR", statement.getTotalDebit()), normalFont));
            document.add(new Paragraph(String.format("Total des credits : %.2f EUR", statement.getTotalCredit()), normalFont));
            document.add(new Paragraph(String.format("Solde de cloture : %.2f EUR", statement.getClosingBalance()), normalFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.addCell(headerCell("Date", headerFont));
            table.addCell(headerCell("Type", headerFont));
            table.addCell(headerCell("Montant", headerFont));

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            for (StatementLine line : statement.getLines()) {
                table.addCell(new PdfPCell(new com.lowagie.text.Phrase(dateFormat.format(line.getOperationDate()), normalFont)));
                table.addCell(new PdfPCell(new com.lowagie.text.Phrase(line.getType().name(), normalFont)));
                table.addCell(new PdfPCell(new com.lowagie.text.Phrase(String.format("%.2f EUR", line.getAmount()), normalFont)));
            }
            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Echec de la generation du PDF", e);
        }
    }

    private PdfPCell headerCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new com.lowagie.text.Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    //un client ne voit que ses propres releves (username) ; le conseiller voit tout
    private Statement findAndCheckAccess(Long id, String username, boolean isConseiller) {
        Statement statement = statementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Releve introuvable"));
        boolean isOwner = statement.getUsername() != null && statement.getUsername().equals(username);
        if (!isConseiller && !isOwner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce releve ne vous appartient pas");
        }
        return statement;
    }

    private void validateMonth(String month) {
        try {
            YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Format de mois invalide (yyyy-MM attendu)");
        }
    }
}
