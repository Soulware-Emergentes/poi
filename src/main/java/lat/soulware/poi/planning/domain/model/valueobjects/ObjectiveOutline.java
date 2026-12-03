package lat.soulware.poi.planning.domain.model.valueobjects;

import java.util.List;

import lat.soulware.poi.planning.domain.model.exceptions.ObjectiveWithoutActivitiesException;
import lat.soulware.poi.shared.domain.model.valueobjects.ValueObject;

/**
 * An objective as an approved plan states it, with the activities it is pursued through, before the
 * plan registers it. The objective it becomes checks its name and description.
 *
 * @param id          the identity the objective is registered under
 * @param name        what the objective is called
 * @param description what the objective is
 * @param activities  its activities, in the order they are numbered, at least one
 */
public record ObjectiveOutline(
    ObjectiveId id,
    Name name,
    Description description,
    List<ActivityOutline> activities
) implements ValueObject {

    public ObjectiveOutline {
        if (activities == null || activities.isEmpty()) {
            throw new ObjectiveWithoutActivitiesException();
        }
        activities = List.copyOf(activities);
    }
}
