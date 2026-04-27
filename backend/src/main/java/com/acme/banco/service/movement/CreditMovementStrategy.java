package com.acme.banco.service.movement;

import com.acme.banco.domain.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class CreditMovementStrategy implements MovementStrategy {
  public TipoMovimiento type() {
    return TipoMovimiento.CREDITO;
  }

  public BigDecimal normalize(BigDecimal amount) {
    return amount.abs();
  }

  public BigDecimal calculate(Cuenta account, BigDecimal currentBalance, BigDecimal amount) {
    return currentBalance.add(normalize(amount));
  }
}
