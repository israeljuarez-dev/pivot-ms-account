package com.proyecto_final.ms_account.application.validator;

import com.proyecto_final.ms_account.application.port.out.dto.ProfileConditionsDto;
import com.proyecto_final.ms_account.domain.exception.*;
import com.proyecto_final.ms_account.domain.model.AccountPerson;
import com.proyecto_final.ms_account.domain.model.AccountTypeEnum;
import com.proyecto_final.ms_account.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_account.domain.model.ProfileCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Aplica las reglas de negocio de las cuentas que comparten la creación y la actualización.
 */
@Slf4j
@Component
public class AccountRulesValidator {

    /**
     * Verifica que las condiciones recibidas correspondan al tipo de cuenta.
     */
    public void validateConditions(
            AccountTypeEnum accountType,
            Integer monthlyMovementLimit,
            BigDecimal maintenanceFee,
            Integer movementDayOfMonth) {
        if (!accountType.acceptsConditions(monthlyMovementLimit, maintenanceFee, movementDayOfMonth)) {
            log.warn("Account rejected, conditions do not match account type {}", accountType);
            throw new InvalidAccountConditionsException(accountType);
        }
    }

    /**
     * Verifica que el tipo de cuenta se ofrezca al tipo de cliente.
     */
    public void validateAccountTypeAllowed(AccountTypeEnum accountType, CustomerTypeEnum customerType) {
        if (!accountType.isAllowedFor(customerType)) {
            log.warn("Account rejected, account type {} not allowed for customer type {}",
                    accountType, customerType);
            throw new AccountTypeNotAllowedException(customerType, accountType);
        }
    }

    /**
     * Verifica que los titulares y firmantes sean válidos para el tipo de cliente.
     */
    public void validateParticipants(
            CustomerTypeEnum customerType, List<AccountPerson> holders, List<AccountPerson> signers) {
        if (!customerType.acceptsParticipants(holders.size(), signers.size())) {
            log.warn("Account rejected, invalid holders ({}) and signers ({}) for customer type {}",
                    holders.size(), signers.size(), customerType);
            throw new InvalidAccountParticipantsException(customerType);
        }
    }

    public boolean requiresProfileValidation(ProfileCodeEnum profileCode, AccountTypeEnum accountType) {
        return (profileCode == ProfileCodeEnum.VIP && accountType == AccountTypeEnum.SAVINGS)
                || (profileCode == ProfileCodeEnum.PYME && accountType == AccountTypeEnum.CHECKING);
    }

    public void validateCreditCardOwned(boolean hasActiveCreditCard, String customerId, ProfileCodeEnum profileCode) {
        if (!hasActiveCreditCard) {
            log.warn("Account rejected, customer {} with profile {} has no active credit card",
                    customerId, profileCode);
            throw new CreditCardRequiredException(customerId, profileCode);
        }
    }

    public void validateVipSavingsConditions(ProfileConditionsDto conditions, BigDecimal minimumDailyAverageBalance) {
        if (minimumDailyAverageBalance == null
                || minimumDailyAverageBalance.compareTo(conditions.minimumDailyAverageBalance()) < 0) {
            log.warn("Account rejected, VIP savings requires a minimum daily average balance of {}",
                    conditions.minimumDailyAverageBalance());
            throw new InvalidProfileAccountConditionsException(ProfileCodeEnum.VIP,
                    "minimumDailyAverageBalance must be at least " + conditions.minimumDailyAverageBalance());
        }
    }

    public void validatePymeCheckingConditions(BigDecimal maintenanceFee) {
        if (maintenanceFee == null || maintenanceFee.compareTo(BigDecimal.ZERO) != 0) {
            log.warn("Account rejected, PYME checking account must be exempt from maintenance fee");
            throw new InvalidProfileAccountConditionsException(ProfileCodeEnum.PYME,
                    "maintenanceFee must be zero, PYME is exempt from the maintenance fee");
        }
    }
}
