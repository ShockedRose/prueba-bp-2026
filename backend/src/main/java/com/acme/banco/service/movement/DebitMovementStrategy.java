package com.acme.banco.service.movement;

import com.acme.banco.domain.*;
import com.acme.banco.exception.BusinessException;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class DebitMovementStrategy implements MovementStrategy {
  public TipoMovimiento type() {
    return TipoMovimiento.DEBITO;
  }

  public BigDecimal normalize(BigDecimal amount) {
    return amount.abs().negate();
  }

  public BigDecimal calculate(Cuenta account, BigDecimal currentBalance, BigDecimal amount) {
    BigDecimal debit = amount.abs();
    if (currentBalance.compareTo(BigDecimal.ZERO) == 0 || currentBalance.compareTo(debit) < 0)
      throw new BusinessException("Saldo no disponble");
    return currentBalance.subtract(debit);
  }
}
