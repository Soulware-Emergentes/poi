package lat.soulware.poi.planning.domain.model.valueobjects;

import lat.soulware.poi.planning.domain.model.exceptions.InvalidLegalDocumentNumberException;
import lat.soulware.poi.planning.domain.model.exceptions.MissingLegalDocumentTypeException;
import lat.soulware.poi.shared.domain.model.valueobjects.ValueObject;

/**
 * The legal document a follow-up task names its beneficiary by, as the beneficiary registry and
 * sgt know them.
 *
 * @param type   the kind of document
 * @param number the document number, in the shape {@code type} requires
 */
public record BeneficiaryLegalDocument(LegalDocumentType type, String number) implements ValueObject {

    public BeneficiaryLegalDocument {
        if (type == null) {
            throw new MissingLegalDocumentTypeException();
        }
        if (!type.matches(number)) {
            throw new InvalidLegalDocumentNumberException(type, number);
        }
    }
}
