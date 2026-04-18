package com.uzcarshare.carservice.api.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ReplaceCarRulesRequest(
        @NotNull List<@Valid CreateCarRuleRequest> rules
) {
}
