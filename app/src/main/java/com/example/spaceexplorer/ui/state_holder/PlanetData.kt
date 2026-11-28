package com.example.spaceexplorer.ui.state_holder

import com.example.spaceexplorer.ui.model.Planet

object PlanetData {

    val planets = listOf(
        Planet(
            id = "mercury",
            name = "Mercury",
            emoji = "🪨",
            description = "Mercury is the smallest planet in the Solar System and the closest to the Sun. Its surface is heavily cratered and resembles our Moon. With no meaningful atmosphere, temperatures swing from -180 °C to 430 °C.",
            diameterKm = 4_879.0,
            distanceFromSunMillionKm = 57.9,
            rotationPeriodDays = 58.6,
            revolutionPeriodDays = 87.97,
            moons = 0,
            funFact = "A year on Mercury lasts less than two Mercury days!"
        ),
        Planet(
            id = "venus",
            name = "Venus",
            emoji = "🌋",
            description = "Venus is the second planet from the Sun and the hottest in the Solar System, with surface temperatures around 465 °C. Its thick CO₂ atmosphere creates a crushing greenhouse effect.",
            diameterKm = 12_104.0,
            distanceFromSunMillionKm = 108.2,
            rotationPeriodDays = -243.0, // retrograde
            revolutionPeriodDays = 224.7,
            moons = 0,
            funFact = "Venus rotates backwards — the Sun rises in the west and sets in the east."
        ),
        Planet(
            id = "earth",
            name = "Earth",
            emoji = "🌍",
            description = "Earth is the third planet from the Sun and the only known planet to harbour life. It has liquid water on its surface, a protective magnetic field, and a nitrogen-oxygen atmosphere.",
            diameterKm = 12_756.0,
            distanceFromSunMillionKm = 149.6,
            rotationPeriodDays = 1.0,
            revolutionPeriodDays = 365.25,
            moons = 1,
            funFact = "Earth is the densest planet in the Solar System."
        ),
        Planet(
            id = "mars",
            name = "Mars",
            emoji = "🔴",
            description = "Mars, the Red Planet, features the tallest volcano in the Solar System (Olympus Mons) and the longest canyon (Valles Marineris). Its thin CO₂ atmosphere and iron-oxide surface give it its distinctive colour.",
            diameterKm = 6_792.0,
            distanceFromSunMillionKm = 227.9,
            rotationPeriodDays = 1.03,
            revolutionPeriodDays = 686.97,
            moons = 2,
            funFact = "Olympus Mons on Mars is nearly 3× the height of Mount Everest."
        ),
        Planet(
            id = "jupiter",
            name = "Jupiter",
            emoji = "🟤",
            description = "Jupiter is the largest planet in the Solar System — more than twice as massive as all other planets combined. Its Great Red Spot is a storm that has raged for at least 350 years.",
            diameterKm = 142_984.0,
            distanceFromSunMillionKm = 778.5,
            rotationPeriodDays = 0.41,
            revolutionPeriodDays = 4_332.59,
            moons = 95,
            funFact = "Jupiter's magnetic field is 20,000 times stronger than Earth's."
        ),
        Planet(
            id = "saturn",
            name = "Saturn",
            emoji = "🪐",
            description = "Saturn is the second-largest planet and the most visually spectacular, known for its stunning ring system made of ice and rock particles. It has a density lower than water.",
            diameterKm = 120_536.0,
            distanceFromSunMillionKm = 1_432.0,
            rotationPeriodDays = 0.44,
            revolutionPeriodDays = 10_759.22,
            moons = 146,
            funFact = "Saturn could float on water — it's less dense than any other planet."
        ),
        Planet(
            id = "uranus",
            name = "Uranus",
            emoji = "🔵",
            description = "Uranus is an ice giant that rotates on its side with an axial tilt of 97.8°. It has a faint ring system and 27 known moons named after Shakespearean characters.",
            diameterKm = 51_118.0,
            distanceFromSunMillionKm = 2_867.0,
            rotationPeriodDays = -0.72, // retrograde
            revolutionPeriodDays = 30_688.5,
            moons = 27,
            funFact = "Uranus radiates less heat than it receives from the Sun — it's the coldest planetary atmosphere at −224 °C."
        ),
        Planet(
            id = "neptune",
            name = "Neptune",
            emoji = "🌊",
            description = "Neptune is the farthest planet from the Sun and the windiest in the Solar System, with storms reaching 2,100 km/h. Its striking blue colour comes from methane in its atmosphere.",
            diameterKm = 49_528.0,
            distanceFromSunMillionKm = 4_515.0,
            rotationPeriodDays = 0.67,
            revolutionPeriodDays = 60_195.0,
            moons = 16,
            funFact = "Neptune was predicted mathematically before it was discovered by telescope."
        )
    )

    fun findById(id: String) = planets.find { it.id == id }
}
