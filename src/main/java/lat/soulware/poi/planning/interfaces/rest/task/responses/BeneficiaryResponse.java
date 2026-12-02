package lat.soulware.poi.planning.interfaces.rest.task.responses;

/**
 * The beneficiary a follow-up visit is for, by their legal document.
 *
 * @param documentType   the kind of legal document, such as {@code DNI}
 * @param documentNumber that document's number
 */
public record BeneficiaryResponse(String documentType, String documentNumber) {
}
