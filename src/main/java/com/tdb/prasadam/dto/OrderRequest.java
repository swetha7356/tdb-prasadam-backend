package com.tdb.prasadam.dto;

import com.tdb.prasadam.entity.PhoneNumber;
import com.tdb.prasadam.entity.TempleCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record OrderRequest(
        @NotBlank @Pattern(regexp = TempleCode.PATTERN, message = "must be 2-10 upper-case letters")
        String templeCode,
        @NotBlank @Size(max = 100) String devoteeName,
        @NotBlank @Pattern(regexp = PhoneNumber.PATTERN, message = "must be a 10-digit Indian mobile number")
        String phone,
        @NotBlank @Size(max = 50) String collectionCounter,
        @NotNull LocalDate collectionDate,
        @NotEmpty List<@Valid @NotNull OrderLineRequest> lines) {
}
