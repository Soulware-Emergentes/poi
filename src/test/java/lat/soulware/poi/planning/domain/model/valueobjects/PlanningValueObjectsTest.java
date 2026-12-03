package lat.soulware.poi.planning.domain.model.valueobjects;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import lat.soulware.poi.planning.domain.model.exceptions.BlankDescriptionException;
import lat.soulware.poi.planning.domain.model.exceptions.InvalidLegalDocumentNumberException;
import lat.soulware.poi.planning.domain.model.exceptions.MissingLegalDocumentTypeException;
import lat.soulware.poi.planning.domain.model.exceptions.MissingPersonIdException;
import lat.soulware.poi.planning.domain.model.exceptions.NonPositiveTargetException;

/**
 * Covers the values the planning model guards: text that must say something, a target that must
 * ask for at least one unit, a beneficiary's legal document, and a person's staff identity.
 */
class PlanningValueObjectsTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void aDescriptionMustSaySomething(String blank) {
        assertThrows(BlankDescriptionException.class, () -> new Description(blank));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1234567", "123456789", "1234567A"})
    void aDniIsEightDigits(String number) {
        assertThrows(
            InvalidLegalDocumentNumberException.class,
            () -> new BeneficiaryLegalDocument(LegalDocumentType.DNI, number)
        );
    }

    @Test
    void aLegalDocumentNamesItsType() {
        assertThrows(MissingLegalDocumentTypeException.class, () -> new BeneficiaryLegalDocument(null, "12345678"));
    }

    @Test
    void aPersonIsNamedByTheirStaffIdentity() {
        assertThrows(MissingPersonIdException.class, () -> new PersonId(null));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void aTargetAsksForAtLeastOneUnit(long units) {
        assertThrows(NonPositiveTargetException.class, () -> new Target(units));
    }

    @Test
    void aTargetOfOneUnitIsAccepted() {
        assertDoesNotThrow(() -> new Target(1));
    }

    @Test
    void legalDocumentsNamingTheSameBeneficiaryAreEqual() {
        assertEquals(
            new BeneficiaryLegalDocument(LegalDocumentType.DNI, "12345678"),
            new BeneficiaryLegalDocument(LegalDocumentType.DNI, "12345678")
        );
    }
}
