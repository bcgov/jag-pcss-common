package ca.bc.gov.open.pcss.models.serializers;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

@Slf4j
public class InstantDeserializer extends ValueDeserializer<Instant> {
    @Override
    public Instant deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) {
        try {
            if (jsonParser.getString().split("-")[0].length() < 4) {
                var sfd = new SimpleDateFormat("dd-MMM-yy hh.mm.ss.SSSSSS a", Locale.US);
                sfd.setTimeZone(TimeZone.getTimeZone("UTC"));
                return sfd.parse(jsonParser.getString()).toInstant();
            } else {
                var sfd = new SimpleDateFormat("yyyy-MMM-dd", Locale.US);
                sfd.setTimeZone(TimeZone.getTimeZone("UTC"));
                return sfd.parse(jsonParser.getString()).toInstant();
            }
        } catch (ParseException e) {
            try {
                var sfd = new SimpleDateFormat("dd-MMM-yy", Locale.US);
                sfd.setTimeZone(TimeZone.getTimeZone("UTC"));
                return sfd.parse(jsonParser.getString()).toInstant();
            } catch (ParseException e2) {
                try {
                    var sfd = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                    sfd.setTimeZone(TimeZone.getTimeZone("UTC"));
                    return sfd.parse(jsonParser.getString()).toInstant();
                } catch (ParseException e3) {
                    return null;
                }
            }
        }
    }
}
