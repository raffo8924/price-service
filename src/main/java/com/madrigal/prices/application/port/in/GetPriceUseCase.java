package com.madrigal.prices.application.port.in;

import com.madrigal.prices.application.dto.GetPriceFilter;
import com.madrigal.prices.application.dto.PriceResult;

public interface GetPriceUseCase {
    PriceResult execute(GetPriceFilter filter);
}
