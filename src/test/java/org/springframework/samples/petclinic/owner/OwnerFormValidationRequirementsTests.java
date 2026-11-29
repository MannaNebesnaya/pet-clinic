package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

/**
 * Witness tests for REQ-5 «owner form validation» (see
 * docs/requirements/REQ-5-owner-form-validation.md): the happy path for a fully populated
 * owner, blank mandatory fields and malformed telephone numbers.
 */
@Tag("REQ-5")
class OwnerFormValidationRequirementsTests {

	private Validator validator;

	@BeforeEach
	void setup() {
		LocaleContextHolder.setLocale(Locale.ENGLISH);
		LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
		localValidatorFactoryBean.afterPropertiesSet();
		this.validator = localValidatorFactoryBean;
	}

	private Owner validOwner() {
		Owner owner = new Owner();
		owner.setFirstName("George");
		owner.setLastName("Franklin");
		owner.setAddress("110 W. Liberty St.");
		owner.setCity("Madison");
		owner.setTelephone("6085551023");
		return owner;
	}

	@Test
	void shouldValidateFullyPopulatedOwner() {
		Set<ConstraintViolation<Owner>> violations = this.validator.validate(validOwner());

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldRejectBlankMandatoryFields() {
		Set<ConstraintViolation<Owner>> violations = this.validator.validate(new Owner());

		assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
			.containsExactlyInAnyOrder("firstName", "lastName", "address", "city", "telephone");
	}

	@ParameterizedTest
	@ValueSource(strings = { "60855510a3", "608555102", "60855510234", "608-55-1023" })
	void shouldRejectInvalidTelephone(String telephone) {
		Owner owner = validOwner();
		owner.setTelephone(telephone);

		Set<ConstraintViolation<Owner>> violations = this.validator.validate(owner);

		assertThat(violations).hasSize(1);
		assertThat(violations.iterator().next().getPropertyPath()).hasToString("telephone");
	}

}
