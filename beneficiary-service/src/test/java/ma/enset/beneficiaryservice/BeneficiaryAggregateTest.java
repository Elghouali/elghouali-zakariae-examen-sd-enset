package ma.enset.beneficiaryservice;

import ma.enset.beneficiaryservice.commands.aggregates.BeneficiaryAggregate;
import ma.enset.common.commands.CreateBeneficiaryCommand;
import ma.enset.common.events.BeneficiaryCreatedEvent;
import ma.enset.common.enums.PersonType;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {

    private AggregateTestFixture<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(
            BeneficiaryAggregate.class);
    }

    @Test
    void shouldCreateBeneficiaryWithValidRib() {

        fixture.givenNoPriorActivity()
            .when(new CreateBeneficiaryCommand(
                "B1", "Ahmed", "Alami",
                "123456789012345678901234",
                PersonType.PHYSICAL))
            .expectEvents(new BeneficiaryCreatedEvent(
                "B1", "Ahmed", "Alami",
                "123456789012345678901234",
                PersonType.PHYSICAL));
    }

    @Test
    void shouldRejectInvalidRib() {

        fixture.givenNoPriorActivity()
            .when(new CreateBeneficiaryCommand(
                "B2", "Ahmed", "Alami",
                "123456",
                PersonType.PHYSICAL))
            .expectException(IllegalArgumentException.class)
            .expectNoEvents();
    }

    @Test
    void shouldRejectMissingFirstName() {

        fixture.givenNoPriorActivity()
            .when(new CreateBeneficiaryCommand(
                "B3", "", "Alami",
                "123456789012345678901234",
                PersonType.PHYSICAL))
            .expectException(IllegalArgumentException.class)
            .expectNoEvents();
    }

    @Test
    void shouldCreateLegalBeneficiary() {

        fixture.givenNoPriorActivity()
            .when(new CreateBeneficiaryCommand(
                "B4", "Company", "Maroc",
                "123456789012345678901234",
                PersonType.LEGAL))
            .expectEvents(new BeneficiaryCreatedEvent(
                "B4", "Company", "Maroc",
                "123456789012345678901234",
                PersonType.LEGAL));
    }
}
