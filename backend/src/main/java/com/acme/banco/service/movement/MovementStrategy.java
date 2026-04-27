package com.acme.banco.service.movement;

import com.acme.banco.domain.*;
import java.math.BigDecimal;

public interface MovementStrategy {
  TipoMovimiento type();

  BigDecimal normalize(BigDecimal amount);

  BigDecimal calculate(Cuenta account, BigDecimal currentBalance, BigDecimal amount);
}
