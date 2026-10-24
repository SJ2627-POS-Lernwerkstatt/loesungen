package ormapping.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class InventoryNumberConverter implements AttributeConverter<InventoryNumber, String> {

    @Override
    public String convertToDatabaseColumn(InventoryNumber inventoryNumber) {
        return inventoryNumber == null ? null : inventoryNumber.value();
    }

    @Override
    public InventoryNumber convertToEntityAttribute(String value) {
        return value == null ? null : InventoryNumber.of(value);
    }
}
