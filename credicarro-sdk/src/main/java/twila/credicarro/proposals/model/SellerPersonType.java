package twila.credicarro.proposals.model;

import twila.credicarro.serialization.EnumMapping;
import twila.credicarro.serialization.NamedWireEnum;

/**
 * Tipo de pessoa do vendedor da intermediação (`tipo_pessoa`). Valores não reconhecidos viram {@link #UNKNOWN}.
 */
public enum SellerPersonType implements NamedWireEnum {
    INDIVIDUAL("FISICA"),
    COMPANY("JURIDICA"),
    UNKNOWN("");

    private final String value;

    SellerPersonType(String value) {
        this.value = value;
    }

    @Override
    public String wireName() {
        return value;
    }

    public static SellerPersonType fromWireName(String name) {
        return EnumMapping.fromWireName(SellerPersonType.class, name);
    }
}
