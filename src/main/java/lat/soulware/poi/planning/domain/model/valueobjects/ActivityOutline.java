package lat.soulware.poi.planning.domain.model.valueobjects;

import lat.soulware.poi.shared.domain.model.valueobjects.HoldsNoInvariants;
import lat.soulware.poi.shared.domain.model.valueobjects.ValueObject;

/**
 * An activity as an approved plan states it, before the plan registers it. The activity it becomes
 * checks each part.
 *
 * @param id              the identity the activity is registered under
 * @param name            what the activity is called
 * @param description     what the activity is
 * @param measurementUnit what it counts toward its target
 * @param target          how many units it sets out to deliver
 */
@HoldsNoInvariants
public record ActivityOutline(
    ActivityId id,
    Name name,
    Description description,
    MeasurementUnit measurementUnit,
    Target target
) implements ValueObject {
}
