package twila.credicarro.proposals.model;

import twila.credicarro.serialization.EnumMapping;
import twila.credicarro.serialization.NamedWireEnum;

/**
 * Decisão do vendedor da intermediação sobre a proposta (`decisao`). Valores não reconhecidos viram {@link #UNKNOWN}.
 */
public enum SellerDecision implements NamedWireEnum {
    INFORMED("INFORMADO"),
    ACCEPTED("ACEITO"),
    REJECTED("RECUSADO"),
    UNKNOWN("");

    private final String value;

    SellerDecision(String value) {
        this.value = value;
    }

    @Override
    public String wireName() {
        return value;
    }

    public static SellerDecision fromWireName(String name) {
        return EnumMapping.fromWireName(SellerDecision.class, name);
    }
}
