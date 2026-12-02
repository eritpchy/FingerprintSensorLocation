package com.surcumference.fingerprintlocation.core;

/** Caller-selected published configuration, without installed-component verification. */
public enum PublishedFirmwareGeometryProfile {
    NOTHING_A069_B4_1_260808_1352;

    public void collect(String manufacturer, String model, String device, String buildId,
                        String display, String incremental, Geometry.DisplayFrame frame, int sensorId,
                        boolean fingerprintFeature, Probe probe) {
        StockFirmwareGeometryProfile profile = StockFirmwareGeometryProfile.NOTHING_A069_B4_1_260808_1352;
        if (!profile.matches(manufacturer,model,device,buildId,display,incremental)
                || sensorId >= 0 || !fingerprintFeature || frame.displayId != 0) return;
        Resolution runtime = probe.resolve(frame,sensorId);
        if (runtime.status != Resolution.Status.UNAVAILABLE && runtime.status != Resolution.Status.ACCESS_DENIED) return;
        if (runtime.typeStatus != Resolution.TypeStatus.UNKNOWN
                && (runtime.typeStatus != Resolution.TypeStatus.KNOWN || !runtime.sensorType.underDisplay())) return;
        if (!profile.supportsFrame(frame)) {
            probe.issue(StockFirmwareGeometryProfile.SOURCE,Resolution.Issue.Code.INVALID_DATA);return;
        }
        probe.add(new Observation(-1,"",Observation.Type.UNDER_DISPLAY,
                Observation.Source.PUBLISHED_FIRMWARE_CONFIGURATION,Geometry.Space.NATIVE_NATURAL,
                profile.configurationBounds(),StockFirmwareGeometryProfile.SOURCE
                + " published HAL sha256=" + StockFirmwareGeometryProfile.HAL_SHA256
                + "; caller-selected report; installed component NOT verified; not physical calibration"));
    }
}
