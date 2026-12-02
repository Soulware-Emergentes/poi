package lat.soulware.poi.planning.domain.model.valueobjects;

import java.util.UUID;

import lat.soulware.poi.planning.domain.model.exceptions.MissingPersonIdException;
import lat.soulware.poi.shared.domain.model.valueobjects.ValueObject;

/**
 * A person as staff identifies them: the objectGUID of their directory account, which the subject
 * of their access token carries. It survives renaming or moving the account.
 *
 * @param value the person's identity
 */
public record PersonId(UUID value) implements ValueObject {

    public PersonId {
        if (value == null) {
            throw new MissingPersonIdException();
        }
    }
}
