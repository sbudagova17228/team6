package shelfwise.service;

import java.math.BigDecimal;
import java.util.Objects;
import shelfwise.model.LibraryRequest;

public record ProcessResult(LibraryRequest request, String deskName, BigDecimal fee, BigDecimal budgetAfter) {

    public ProcessResult {
        Objects.requireNonNull(request, "Request cannot be null");
        Objects.requireNonNull(deskName, "Desk name cannot be null");
        Objects.requireNonNull(fee, "Fee cannot be null");
        Objects.requireNonNull(budgetAfter, "Budget cannot be null");
    }

    public String toDisplayString() {
        return "[OK] " + request.getClass().getSimpleName() + " #" + request.get_requestId()
                + " (" + request.get_memberName() + ") handled by " + deskName + ".\n"
                + "     " + request.getSummary() + ". Budget +" + LibraryEngine.formatMoney(fee);
    }
}
