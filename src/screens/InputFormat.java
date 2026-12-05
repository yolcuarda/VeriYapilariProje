package screens;

import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.util.StringConverter;
import utils.DateUtils;
import utils.InputMask;
import utils.Validator;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Yazarken biçim veren kutular. Kural tek yerde dursun diye bütün formlar bunu kullanır.
public final class InputFormat {

    private InputFormat() {
    }

    public static void date(TextField field) {
        mask(field, InputMask.DATE);
        // Yıl yazarken tamamlanamaz: "20" hem 2020 hem 2026'nın başı olabilir
        field.focusedProperty().addListener((obs, old, focused) -> {
            if (!focused) {
                field.setText(InputMask.completeYear(field.getText()));
            }
        });
    }

    public static void time(TextField field) {
        mask(field, InputMask.TIME);
    }

    public static void date(DatePicker picker) {
        picker.setPromptText("gg.aa.yy");
        picker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : DateUtils.format(date);
            }

            // Geçersiz tarihte kutu boşalır; eski tarih sessizce kaydedilmesin
            @Override
            public LocalDate fromString(String text) {
                if (text == null) {
                    return null;
                }
                try {
                    return DateUtils.parse(InputMask.completeYear(text.trim()));
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        mask(picker.getEditor(), InputMask.DATE);
        picker.getEditor().focusedProperty().addListener((obs, old, focused) -> {
            if (!focused) {
                String completed = InputMask.completeYear(picker.getEditor().getText());
                picker.getEditor().setText(completed);
                picker.setValue(picker.getConverter().fromString(completed));
            }
        });
    }

    // Yalnızca pozitif tam sayı rakamlarına izin verir (süre alanları için)
    public static void integer(TextField field, int maxDigits) {
        field.setTextFormatter(new TextFormatter<String>(change -> {
            String text = change.getControlNewText();
            if (text.length() > maxDigits) {
                return null;
            }
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c < '0' || c > '9') {
                    return null;
                }
            }
            return change;
        }));
    }

    // Kişi adına rakam yazılamaz, yapıştırılan yazıdaki rakamlar da ayıklanır
    public static void name(TextField field) {
        field.setTextFormatter(new TextFormatter<String>(change -> {
            String text = change.getText();
            StringBuilder allowed = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                if (Validator.isNameCharacter(text.charAt(i))) {
                    allowed.append(text.charAt(i));
                }
            }
            if (allowed.length() != text.length()) {
                change.setText(allowed.toString());
                int caret = change.getRangeStart() + allowed.length();
                change.selectRange(caret, caret);
            }
            return change;
        }));
    }

    private static void mask(TextField field, InputMask mask) {
        field.setTextFormatter(new TextFormatter<String>(change -> {
            // Silerken karışılmaz, yoksa silinen ayırıcı hemen geri gelir
            if (!change.isAdded()) {
                return change;
            }
            String text = change.getControlNewText();
            int caret = change.getCaretPosition();
            if (caret < text.length() && mask.fits(text)) {
                return change;
            }
            String formatted = mask.format(text);
            if (formatted == null) {
                return null;
            }
            String beforeCaret = mask.format(text.substring(0, caret));
            int newCaret = beforeCaret == null || beforeCaret.length() > formatted.length()
                    ? formatted.length() : beforeCaret.length();
            change.setRange(0, change.getControlText().length());
            change.setText(formatted);
            change.selectRange(newCaret, newCaret);
            return change;
        }));
    }
}
