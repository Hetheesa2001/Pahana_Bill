package com.pahana.bill.util;

import java.util.List;
import java.util.ArrayList;

/**
 * Validation Result class for business rule validation
 * Demonstrates result object pattern
 */
public class ValidationResult {
    private boolean isValid;
    private List<String> errors;
    private List<String> warnings;
    
    public ValidationResult() {
        this.isValid = true;
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }
    
    public ValidationResult(boolean isValid) {
        this.isValid = isValid;
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }
    
    public boolean isValid() { return isValid; }
    public void setValid(boolean valid) { isValid = valid; }
    
    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
    
    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }
    
    public void addError(String error) {
        this.errors.add(error);
        this.isValid = false;
    }
    
    public void addWarning(String warning) {
        this.warnings.add(warning);
    }
    
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
    
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }
    
    public String getErrorMessage() {
        return String.join("; ", errors);
    }
    
    public String getWarningMessage() {
        return String.join("; ", warnings);
    }
} 