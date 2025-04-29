package fr.sisram.barkousframework.exceptions.contract.errorpayload;

import java.io.Serializable;
import java.util.Objects;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorMessage implements Serializable {

    private String message;

    private String field;

    private String value;

    private AlertLevel alertLevel;

    public ErrorMessage(String message, String field, String value, AlertLevel severity) {
        this.setMessage(message);
        this.setSeverity(severity);
        this.field = field;
        this.value = value;
    }

    public ErrorMessage(String message, AlertLevel severity) {
        this.setMessage(message);
        this.setSeverity(severity);
    }

    private void setMessage(String message) {
        this.message = Objects.isNull(message) ? "" : message;
    }

    private void setSeverity(AlertLevel severity) {
        this.alertLevel = Objects.isNull(severity) ? AlertLevel.INFO : severity;
    }
}
