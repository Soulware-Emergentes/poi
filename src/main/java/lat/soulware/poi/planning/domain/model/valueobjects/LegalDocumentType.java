package lat.soulware.poi.planning.domain.model.valueobjects;

import java.util.Arrays;
import java.util.regex.Pattern;

import lat.soulware.poi.planning.domain.model.exceptions.UnknownLegalDocumentTypeException;
import lat.soulware.poi.shared.domain.model.valueobjects.ValueObject;

/** The kind of legal document identifying a beneficiary, and the shape its number must take. */
public enum LegalDocumentType implements ValueObject {
    DNI(Pattern.compile("^\\d{8}$")),
    FOREIGNER_ID_CARD(Pattern.compile("^[A-Za-z0-9]{9,12}$")),
    PASSPORT(Pattern.compile("^[A-Za-z0-9]{6,12}$"));

    private final Pattern numberPattern;

    LegalDocumentType(Pattern numberPattern) {
        this.numberPattern = numberPattern;
    }

    /**
     * @param name a type as written, such as {@code DNI}
     * @return the type it names, or null when nothing is written
     * @throws UnknownLegalDocumentTypeException if it names no type
     */
    public static LegalDocumentType parse(String name) {
        if (name == null) {
            return null;
        }
        return Arrays.stream(LegalDocumentType.values())
            .filter(type -> type.name().equals(name))
            .findFirst()
            .orElseThrow(() -> new UnknownLegalDocumentTypeException(name));
    }

    /**
     * @param number the document number to check
     * @return whether {@code number} has the shape this document type requires
     */
    public boolean matches(String number) {
        return number != null && this.numberPattern.matcher(number).matches();
    }
}
