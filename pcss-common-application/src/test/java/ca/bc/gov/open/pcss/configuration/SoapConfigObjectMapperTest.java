package ca.bc.gov.open.pcss.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import ca.bc.gov.open.wsdl.pcss.three.Day;
import ca.bc.gov.open.wsdl.pcss.three.ResourceType;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

/**
 * Jackson 3 changed several defaults. These tests pin down the behaviour the JAXB generated models
 * and the ORDS date formats depend on.
 */
class SoapConfigObjectMapperTest {

    private final ObjectMapper mapper = new SoapConfig(null).objectMapper();

    @Test
    void populatesJaxbCollectionsThroughTheirGetters() {
        ResourceType resource =
                mapper.readValue(
                        "{\"agencyId\":\"X\",\"availableRoom\":[{\"courtAgencyId\":\"A\",\"courtRoomCd\":\"B\"}]}",
                        ResourceType.class);

        assertThat(resource.getAgencyId()).isEqualTo("X");
        assertThat(resource.getAvailableRoom()).hasSize(1);
        assertThat(resource.getAvailableRoom().get(0).getCourtRoomCd()).isEqualTo("B");
    }

    @Test
    void readsOrdsDatesAndWritesThemInTheOrdsFormat() {
        Day day = mapper.readValue("{\"availabilityDt\":\"2024-Jan-05\"}", Day.class);

        assertThat(day.getAvailabilityDt()).isEqualTo(Instant.parse("2024-01-05T00:00:00Z"));
        assertThat(mapper.writeValueAsString(day)).contains("\"availabilityDt\":\"2024-01-04 17:00:00\"");
    }

    @Test
    void ignoresUnknownProperties() {
        Day day = mapper.readValue("{\"somethingNew\":1,\"dayOfMonth\":\"7\"}", Day.class);

        assertThat(day.getDayOfMonth()).isEqualTo("7");
    }
}
