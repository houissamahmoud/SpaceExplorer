package com.example.spaceexplorer.ui.state_holder

import com.example.spaceexplorer.ui.model.SpaceEvent
import com.example.spaceexplorer.ui.model.SpaceEventType

object SpaceWeatherData {

    val sampleEvents = listOf(
        SpaceEvent(
            id = "sf1",
            type = SpaceEventType.SOLAR_FLARE,
            title = "X2.1 Solar Flare",
            date = "2026-11-20",
            intensity = "X2.1",
            description = "An intense X-class solar flare erupted from active region AR3540. The flare peaked at 14:32 UTC and caused brief radio blackouts over parts of Europe and Asia."
        ),
        SpaceEvent(
            id = "sf2",
            type = SpaceEventType.SOLAR_FLARE,
            title = "M5.3 Solar Flare",
            date = "2026-11-18",
            intensity = "M5.3",
            description = "A moderate M-class flare was observed at AR3538. No significant Earth-directed effects were recorded."
        ),
        SpaceEvent(
            id = "cme1",
            type = SpaceEventType.CME,
            title = "Full-Halo CME",
            date = "2026-11-21",
            intensity = "High",
            description = "A full-halo coronal mass ejection was detected by SOHO/LASCO. Estimated arrival at Earth in 2–3 days. Impact expected to cause G2-G3 geomagnetic storm conditions."
        ),
        SpaceEvent(
            id = "cme2",
            type = SpaceEventType.CME,
            title = "Partial-Halo CME",
            date = "2026-11-19",
            intensity = "Moderate",
            description = "A partial-halo CME was launched following the M5.3 flare. It has a glancing-blow trajectory; minor storm activity possible."
        ),
        SpaceEvent(
            id = "geo1",
            type = SpaceEventType.GEOMAGNETIC_STORM,
            title = "G3 Geomagnetic Storm",
            date = "2026-11-24",
            intensity = "G3 — Strong",
            description = "A strong G3 geomagnetic storm hit Earth following the full-halo CME. Aurora borealis was visible as far south as 45°N latitude. Some power-grid fluctuations reported."
        ),
        SpaceEvent(
            id = "geo2",
            type = SpaceEventType.GEOMAGNETIC_STORM,
            title = "G1 Geomagnetic Storm",
            date = "2026-11-22",
            intensity = "G1 — Minor",
            description = "A minor geomagnetic storm caused by the partial-halo CME arrived. High-latitude auroras were enhanced; no significant infrastructure impacts."
        )
    )
}
