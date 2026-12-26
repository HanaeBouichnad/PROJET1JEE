package org.sid.bankaccountservice.services;

import org.sid.bankaccountservice.dtos.OperationRequestDTO;
import org.sid.bankaccountservice.dtos.OperationResponseDTO;
import org.sid.bankaccountservice.entities.BankAccount;
import org.sid.bankaccountservice.entities.Operation;
import org.sid.bankaccountservice.enums.OperationType;
import org.sid.bankaccountservice.mappers.OperationMapper;
import org.sid.bankaccountservice.repositories.BankAccountRepository;
import org.sid.bankaccountservice.repositories.OperationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;

@Service
public class OperationService {

    private final OperationRepository operationRepository;
    private final BankAccountRepository bankAccountRepository;
    private final OperationMapper operationMapper;

    public OperationService(OperationRepository operationRepository,
                            BankAccountRepository bankAccountRepository,
                            OperationMapper operationMapper) {
        this.operationRepository = operationRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.operationMapper = operationMapper;
    }

    @Transactional
    public OperationResponseDTO addOperation(OperationRequestDTO dto) {
        if (dto.getAccountId() == null || dto.getType() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le compte et le type sont obligatoires");
        }
        if (dto.getAmount() == null || dto.getAmount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant doit etre positif");
        }
        BankAccount bankAccount = bankAccountRepository.findById(dto.getAccountId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));

        if (dto.getType() == OperationType.DEBIT) {
            if (bankAccount.getBalance() < dto.getAmount()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solde insuffisant");
            }
            bankAccount.setBalance(bankAccount.getBalance() - dto.getAmount());
        } else {
            bankAccount.setBalance(bankAccount.getBalance() + dto.getAmount());
        }
        bankAccountRepository.save(bankAccount);

        Operation operation = Operation.builder()
                .accountId(bankAccount.getId())
                .type(dto.getType())
                .amount(dto.getAmount())
                .operationDate(new Date())
                .build();
        return operationMapper.fromOperation(operationRepository.save(operation));
    }

    public List<OperationResponseDTO> getOperationsByAccount(String accountId) {
        return operationRepository.findByAccountId(accountId).stream()
                .map(operationMapper::fromOperation)
                .toList();
    }

    //operations posterieures a une date donnee (pour calculer le solde de cloture d'un releve)
    public List<OperationResponseDTO> getOperationsAfter(String accountId, Date date) {
        return operationRepository.findByAccountIdAndOperationDateAfter(accountId, date).stream()
                .map(operationMapper::fromOperation)
                .toList();
    }
}