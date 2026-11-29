package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Witness tests for REQ-2 «owner search by last name» (see
 * docs/requirements/REQ-2-owner-search.md): prefix match happy path, case insensitivity
 * edge case and the no-match negative case, exercised against the real
 * {@link OwnerRepository} on H2 seed data.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@Tag("REQ-2")
class OwnerSearchRequirementsTests {

	@Autowired
	private OwnerRepository owners;

	private final Pageable pageable = Pageable.unpaged();

	@Test
	void shouldFindOwnersByLastNamePrefix() {
		Page<Owner> found = this.owners.findByLastNameStartingWith("Dav", pageable);

		assertThat(found).hasSize(2);
		assertThat(found).allSatisfy(owner -> assertThat(owner.getLastName()).startsWith("Dav"));
	}

	@Test
	void shouldFindOwnersRegardlessOfLastNameCase() {
		Page<Owner> found = this.owners.findByLastNameStartingWith("davis", pageable);

		assertThat(found).hasSize(2);
		assertThat(found).allSatisfy(owner -> assertThat(owner.getLastName()).isEqualTo("Davis"));
	}

	@Test
	void shouldReturnNoOwnersWhenNothingMatches() {
		Page<Owner> found = this.owners.findByLastNameStartingWith("UnknownSurname", pageable);

		assertThat(found).isEmpty();
	}

}
