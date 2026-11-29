package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Witness tests for REQ-4 «visit booking» (see docs/requirements/REQ-4-visit-booking.md):
 * a visit is attached to an owned pet, and an unknown pet identifier is rejected without
 * creating a visit.
 */
@Tag("REQ-4")
class OwnerVisitRequirementsTests {

	private Owner ownerWithPet(int petId) {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Max");
		pet.setBirthDate(LocalDate.now().minusYears(2));
		owner.addPet(pet);
		pet.setId(petId);
		return owner;
	}

	@Test
	void shouldAddVisitToOwnedPet() {
		Owner owner = ownerWithPet(1);
		Visit visit = new Visit();
		visit.setDescription("rabies shot");

		owner.addVisit(1, visit);

		assertThat(owner.getPet(1).getVisits()).containsExactly(visit);
	}

	@Test
	void shouldRejectVisitForUnknownPetId() {
		Owner owner = ownerWithPet(1);
		Visit visit = new Visit();
		visit.setDescription("rabies shot");

		assertThatThrownBy(() -> owner.addVisit(999, visit)).isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Invalid Pet identifier!");
		assertThat(owner.getPet(1).getVisits()).isEmpty();
	}

}
