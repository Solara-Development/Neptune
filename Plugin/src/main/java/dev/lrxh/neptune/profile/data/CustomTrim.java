package dev.lrxh.neptune.profile.data;

import dev.lrxh.neptune.utils.ItemUtils;
import lombok.Getter;

@Getter
public final class CustomTrim {
    public static final CustomTrim NONE = new CustomTrim(null, null);

    private final String patternKey;
    private final String materialKey;

    public CustomTrim(String patternKey, String materialKey) {
        this.patternKey = patternKey;
        this.materialKey = materialKey;
    }

    public boolean isNone() {
        return patternKey == null && materialKey == null;
    }

    public static CustomTrim fromStorage(String patternKey, String materialKey, boolean none) {
        if (none) return NONE;
        if (patternKey == null || materialKey == null) return null;
        if (!patternKey.contains(":") || !materialKey.contains(":")) return null;
        if (ItemUtils.getArmorTrim(materialKey, patternKey) == null) return null;
        return new CustomTrim(patternKey, materialKey);
    }
}
