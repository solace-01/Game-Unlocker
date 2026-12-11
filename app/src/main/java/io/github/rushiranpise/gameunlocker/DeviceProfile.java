package io.github.rushiranpise.gameunlocker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable, internally consistent hardware & build profiles for real flagship devices.
 * Every field (brand, manufacturer, model, device, product, board, hardware, SoC,
 * fingerprint, and GPU) matches the same physical device to prevent fingerprint
 * mismatch flags.
 */
public final class DeviceProfile {

    public final String id;
    public final String displayName;
    public final String marketName;
    public final String manufacturer;
    public final String brand;
    public final String model;
    public final String device;
    public final String product;
    public final String board;
    public final String hardware;
    public final String socModel;
    public final String socManufacturer;
    public final String buildId;
    public final String displayId;
    public final String fingerprint;
    public final String gpuVendor;
    public final String gpuRenderer;

    private DeviceProfile(
            String id,
            String displayName,
            String marketName,
            String manufacturer,
            String brand,
            String model,
            String device,
            String product,
            String board,
            String hardware,
            String socModel,
            String socManufacturer,
            String buildId,
            String displayId,
            String fingerprint,
            String gpuVendor,
            String gpuRenderer
    ) {
        this.id = id;
        this.displayName = displayName;
        this.marketName = marketName;
        this.manufacturer = manufacturer;
        this.brand = brand;
        this.model = model;
        this.device = device;
        this.product = product;
        this.board = board;
        this.hardware = hardware;
        this.socModel = socModel;
        this.socManufacturer = socManufacturer;
        this.buildId = buildId;
        this.displayId = displayId;
        this.fingerprint = fingerprint;
        this.gpuVendor = gpuVendor;
        this.gpuRenderer = gpuRenderer;
    }

    // Modern flagship presets (recommended for UE5 / Tencent / modern titles)
    public static final DeviceProfile S25U = new DeviceProfile(
            "S25U",
            "Samsung Galaxy S25 Ultra (SD 8 Elite)",
            "Galaxy S25 Ultra",
            "samsung",
            "samsung",
            "SM-S938B",
            "pa3q",
            "pa3qxxx",
            "sun",
            "qcom",
            "SM8750",
            "QTI",
            "AP3A.240905.015",
            "AP3A.240905.015.S938BXXU1AYB4",
            "samsung/pa3qxxx/pa3q:15/AP3A.240905.015/S938BXXU1AYB4:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 830"
    );

    public static final DeviceProfile S26U = new DeviceProfile(
            "S26U",
            "Samsung Galaxy S26 Ultra (SD 8 Elite Gen 5)",
            "Galaxy S26 Ultra",
            "samsung",
            "samsung",
            "SM-S948B",
            "m3q",
            "m3qxxx",
            "canoe",
            "qcom",
            "SM8850",
            "QTI",
            "BP2A.250605.031",
            "BP2A.250605.031.S948BXXU1AZB2",
            "samsung/m3qxxx/m3q:16/BP2A.250605.031/S948BXXU1AZB2:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 840"
    );

    public static final DeviceProfile S24U = new DeviceProfile(
            "S24U",
            "Samsung Galaxy S24 Ultra (SD 8 Gen 3)",
            "Galaxy S24 Ultra",
            "samsung",
            "samsung",
            "SM-S928B",
            "e3q",
            "e3qxxx",
            "pineapple",
            "qcom",
            "SM8650",
            "QTI",
            "UP1A.231005.007",
            "UP1A.231005.007.S928BXXU3AXH7",
            "samsung/e3qxxx/e3q:14/UP1A.231005.007/S928BXXU3AXH7:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 750"
    );

    public static final DeviceProfile ROG8P = new DeviceProfile(
            "ROG8P",
            "ASUS ROG Phone 8 Pro (SD 8 Gen 3)",
            "ROG Phone 8 Pro",
            "asus",
            "asus",
            "ASUS_AI2401",
            "AI2401",
            "WW_AI2401",
            "pineapple",
            "qcom",
            "SM8650",
            "QTI",
            "UKQ1.230924.001",
            "UKQ1.230924.001.34.1420.1420.419",
            "asus/WW_AI2401/AI2401:14/UKQ1.230924.001/34.1420.1420.419:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 750"
    );

    public static final DeviceProfile OP12 = new DeviceProfile(
            "OP12",
            "OnePlus 12 (SD 8 Gen 3)",
            "OnePlus 12",
            "OnePlus",
            "OnePlus",
            "CPH2581",
            "OP5929L1",
            "CPH2581",
            "pineapple",
            "qcom",
            "SM8650",
            "QTI",
            "UKQ1.230924.001",
            "CPH2581_14.0.0.840(EX01)",
            "OnePlus/CPH2581/OP5929L1:14/UKQ1.230924.001/U.1920e21-1-2:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 750"
    );

    public static final DeviceProfile MI14U = new DeviceProfile(
            "MI14U",
            "Xiaomi 14 Ultra (SD 8 Gen 3)",
            "Xiaomi 14 Ultra",
            "Xiaomi",
            "Xiaomi",
            "24030PN60G",
            "aurora",
            "aurora_global",
            "pineapple",
            "qcom",
            "SM8650",
            "QTI",
            "UKQ1.231003.002",
            "UKQ1.231003.002",
            "Xiaomi/aurora_global/aurora:14/UKQ1.231003.002/V816.0.9.0.UNAMIXM:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 750"
    );

    // Established profiles for existing supported games
    public static final DeviceProfile ROG6 = new DeviceProfile(
            "ROG6",
            "ASUS ROG Phone 6 (SD 8+ Gen 1)",
            "ROG Phone 6",
            "asus",
            "asus",
            "ASUS_AI2201",
            "AI2201",
            "WW_AI2201",
            "taro",
            "qcom",
            "SM8475",
            "QTI",
            "TKQ1.220807.001",
            "TKQ1.220807.001.33.0610.2810.220",
            "asus/WW_AI2201/AI2201:13/TKQ1.220807.001/33.0610.2810.220:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 730"
    );

    public static final DeviceProfile IQ11P = new DeviceProfile(
            "IQ11P",
            "iQOO 11 Pro (SD 8 Gen 2)",
            "iQOO 11 Pro",
            "vivo",
            "vivo",
            "V2243A",
            "PD2243",
            "PD2243",
            "kalama",
            "qcom",
            "SM8550",
            "QTI",
            "TP1A.220624.014",
            "TP1A.220624.014 release-keys",
            "vivo/PD2243/PD2243:13/TP1A.220624.014/compiler08181745:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 740"
    );

    public static final DeviceProfile MI13P = new DeviceProfile(
            "MI13P",
            "Xiaomi 13 Pro (SD 8 Gen 2)",
            "Xiaomi 13 Pro",
            "Xiaomi",
            "Xiaomi",
            "2210132C",
            "nuwa",
            "nuwa",
            "kalama",
            "qcom",
            "SM8550",
            "QTI",
            "UKQ1.230804.001",
            "UKQ1.230804.001",
            "Xiaomi/nuwa/nuwa:14/UKQ1.230804.001/V816.0.8.0.UMBCNXM:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 740"
    );

    public static final DeviceProfile F5 = new DeviceProfile(
            "F5",
            "POCO F5 (SD 7+ Gen 2)",
            "POCO F5",
            "Xiaomi",
            "POCO",
            "23049PCD8G",
            "marble",
            "marble_global",
            "taro",
            "qcom",
            "SM7475",
            "QTI",
            "UKQ1.230804.001",
            "UKQ1.230804.001",
            "POCO/marble_global/marble:14/UKQ1.230804.001/V816.0.7.0.UMRMIXM:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 725"
    );

    public static final DeviceProfile MI11TP = new DeviceProfile(
            "MI11TP",
            "Xiaomi 11T Pro (SD 888)",
            "Xiaomi 11T Pro",
            "Xiaomi",
            "Xiaomi",
            "2107113SI",
            "vili",
            "vili_in",
            "lahaina",
            "qcom",
            "SM8350",
            "QTI",
            "TKQ1.220829.002",
            "TKQ1.220829.002",
            "Xiaomi/vili_in/vili:13/TKQ1.220829.002/V14.0.5.0.TKDINXM:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 660"
    );

    public static final DeviceProfile OP9P = new DeviceProfile(
            "OP9P",
            "OnePlus 9 Pro (SD 888)",
            "OnePlus 9 Pro",
            "OnePlus",
            "OnePlus",
            "LE2123",
            "OnePlus9Pro",
            "OnePlus9Pro_EEA",
            "lahaina",
            "qcom",
            "SM8350",
            "QTI",
            "SKQ1.210216.001",
            "LE2123_13.1.0.590(EX01)",
            "OnePlus/OnePlus9Pro_EEA/OnePlus9Pro:13/SKQ1.210216.001/R.11284e6-1-2:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 660"
    );

    public static final DeviceProfile OP8P = new DeviceProfile(
            "OP8P",
            "OnePlus 8 Pro (SD 865)",
            "OnePlus 8 Pro",
            "OnePlus",
            "OnePlus",
            "IN2020",
            "OnePlus8Pro",
            "OnePlus8Pro",
            "kona",
            "qcom",
            "SM8250",
            "QTI",
            "RKQ1.211119.001",
            "IN2020_13.1.0.582(EX01)",
            "OnePlus/OnePlus8Pro/OnePlus8Pro:13/RKQ1.211119.001/Q.11284e6-1:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 650"
    );

    public static final DeviceProfile XP5 = new DeviceProfile(
            "XP5",
            "Sony Xperia 5 II (SD 865)",
            "Xperia 5 II",
            "Sony",
            "Sony",
            "SO-52A",
            "SO-52A",
            "SO-52A",
            "kona",
            "qcom",
            "SM8250",
            "QTI",
            "58.2.B.0.520",
            "58.2.B.0.520",
            "Sony/SO-52A/SO-52A:12/58.2.B.0.520/058002B000520:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 650"
    );

    public static final DeviceProfile BS4 = new DeviceProfile(
            "BS4",
            "Black Shark 4 (SD 870)",
            "Black Shark 4",
            "blackshark",
            "blackshark",
            "2SM-X706B",
            "penrose",
            "penrose_eea",
            "kona",
            "qcom",
            "SM8250",
            "QTI",
            "SKQ1.211006.001",
            "JOYUI13.0.4.2206240OS00MP3",
            "blackshark/penrose_eea/penrose:12/SKQ1.211006.001/2206240:user/release-keys",
            "Qualcomm",
            "Adreno (TM) 650"
    );

    private static final Map<String, DeviceProfile> PROFILES;
    private static final List<DeviceProfile> ORDERED_LIST;

    static {
        Map<String, DeviceProfile> map = new LinkedHashMap<>();
        DeviceProfile[] all = new DeviceProfile[]{
                S25U, S26U, S24U, ROG8P, OP12, MI14U,
                ROG6, IQ11P, MI13P, F5, MI11TP, OP9P, OP8P, XP5, BS4
        };
        List<DeviceProfile> list = new ArrayList<>(all.length);
        for (DeviceProfile p : all) {
            map.put(p.id, p);
            list.add(p);
        }
        PROFILES = Collections.unmodifiableMap(map);
        ORDERED_LIST = Collections.unmodifiableList(list);
    }

    public static DeviceProfile getById(String id) {
        if (id == null) {
            return null;
        }
        return PROFILES.get(id);
    }

    public static DeviceProfile getOrDefault(String id, DeviceProfile fallback) {
        DeviceProfile p = getById(id);
        return p != null ? p : fallback;
    }

    public static List<DeviceProfile> all() {
        return ORDERED_LIST;
    }
}
