package com.ipaudiophile.connect

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

enum class Cat(val label: String) { MOOD("Moods"), FOCUS("Focus"), ACTIVITY("Activities"), NIGHT("Evening and Sleep"), WEATHER("Weather") }

/** One scene. Each flavour is a search phrase that is handed to the music app the user chose. */
class Mood(
    val id: String,
    val name: String,
    val tagline: String,
    val cat: Cat,
    val icon: ImageVector,
    val a: Color,
    val b: Color,
    val flavours: List<Pair<String, String>>,
    val hours: IntRange = 0..23,
)

private fun c(h: Long) = Color(0xFF000000 or h)

val MOODS = listOf(
    Mood("happy", "Feel Good", "Bright songs for a lighter day", Cat.MOOD, Icons.Filled.WbSunny, c(0xF59E0B), c(0xEF4444),
        listOf("Feel good hits" to "feel good songs playlist", "Sunny pop" to "sunny day pop playlist", "Bollywood happy" to "happy bollywood songs playlist", "Singalong" to "singalong songs playlist"), 6..16),
    Mood("calm", "Calm Down", "Slow the room, slow the breath", Cat.MOOD, Icons.Filled.SelfImprovement, c(0x38BDF8), c(0x6366F1),
        listOf("Calm acoustic" to "calm acoustic playlist", "Soft piano" to "calm piano playlist", "Peaceful instrumentals" to "peaceful instrumental music", "Breathing space" to "meditation calm music")),
    Mood("sad", "Rainy Heart", "For when you want to feel it", Cat.MOOD, Icons.Filled.Cloud, c(0x64748B), c(0x1E3A8A),
        listOf("Sad songs" to "sad songs playlist", "Heartbreak" to "heartbreak songs playlist", "Hindi sad" to "sad hindi songs playlist", "Slow and soft" to "slow sad songs acoustic"), 17..23),
    Mood("love", "Romance", "Soft light, close company", Cat.MOOD, Icons.Filled.Favorite, c(0xF472B6), c(0xBE123C),
        listOf("Love songs" to "love songs playlist", "Slow dance" to "slow dance songs playlist", "Hindi romantic" to "romantic hindi songs playlist", "Candlelight jazz" to "romantic jazz playlist"), 18..23),
    Mood("nostalgia", "Nostalgia", "Songs from another time", Cat.MOOD, Icons.Filled.History, c(0xD97706), c(0x7C2D12),
        listOf("90s hits" to "90s hits playlist", "2000s throwback" to "2000s throwback playlist", "Old Hindi classics" to "old hindi classics playlist", "Retro road" to "retro songs playlist")),
    Mood("confidence", "Main Character", "Walk in like the soundtrack is yours", Cat.MOOD, Icons.Filled.Bolt, c(0xA855F7), c(0xEC4899),
        listOf("Confidence boost" to "confidence boost playlist", "Power pop" to "power pop playlist", "Hype" to "hype songs playlist", "Hip hop energy" to "hip hop workout playlist"), 6..18),

    Mood("deep", "Deep Focus", "Quiet, steady, no distractions", Cat.FOCUS, Icons.Filled.Psychology, c(0x14B8A6), c(0x0F172A),
        listOf("Deep focus" to "deep focus playlist", "Instrumental focus" to "instrumental focus music", "Ambient work" to "ambient music for work", "No lyrics" to "focus music no lyrics"), 8..17),
    Mood("study", "Study Session", "Long hours, easy on the mind", Cat.FOCUS, Icons.Filled.MenuBook, c(0x22C55E), c(0x065F46),
        listOf("Lo-fi study" to "lofi study playlist", "Classical study" to "classical music for studying", "Piano study" to "piano for studying", "Exam mode" to "exam study music"), 8..23),
    Mood("coding", "Code Flow", "Headphones on, tickets down", Cat.FOCUS, Icons.Filled.Code, c(0x3B82F6), c(0x0F172A),
        listOf("Coding focus" to "coding music playlist", "Synthwave" to "synthwave playlist", "Electronic focus" to "electronic focus playlist", "Chillhop" to "chillhop playlist"), 9..23),
    Mood("reading", "Reading Nook", "A page, a lamp, soft sound", Cat.FOCUS, Icons.Filled.AutoStories, c(0xA16207), c(0x422006),
        listOf("Reading music" to "music for reading playlist", "Cosy acoustic" to "cosy acoustic playlist", "Soft classical" to "soft classical playlist", "Bookshop jazz" to "cafe jazz playlist")),

    Mood("workout", "Workout", "Push through the last set", Cat.ACTIVITY, Icons.Filled.FitnessCenter, c(0xEF4444), c(0x7F1D1D),
        listOf("Gym hits" to "gym workout playlist", "Hip hop gym" to "hip hop workout playlist", "Bollywood workout" to "bollywood workout playlist", "EDM cardio" to "edm workout playlist"), 5..20),
    Mood("run", "Morning Run", "Steady beat, open road", Cat.ACTIVITY, Icons.Filled.DirectionsRun, c(0xF97316), c(0xB91C1C),
        listOf("Running" to "running playlist", "Tempo 160" to "running 160 bpm playlist", "Pop run" to "pop running playlist", "Trail" to "trail running music"), 4..9),
    Mood("drive", "Night Drive", "City lights and a long road", Cat.ACTIVITY, Icons.Filled.DirectionsCar, c(0x6366F1), c(0x020617),
        listOf("Night drive" to "night drive playlist", "Synthwave drive" to "synthwave night drive", "Hindi highway" to "hindi road trip songs", "Late night R&B" to "late night rnb playlist"), 19..23),
    Mood("commute", "Commute", "Make the traffic bearable", Cat.ACTIVITY, Icons.Filled.DirectionsBus, c(0x0EA5E9), c(0x1E40AF),
        listOf("Commute" to "commute playlist", "Upbeat start" to "upbeat morning playlist", "Indie morning" to "indie morning playlist", "Hindi pop" to "hindi pop playlist"), 7..10),
    Mood("cook", "Cooking", "Something good in the kitchen", Cat.ACTIVITY, Icons.Filled.Restaurant, c(0xEAB308), c(0xB45309),
        listOf("Kitchen groove" to "cooking playlist", "Italian dinner" to "italian dinner playlist", "Bollywood kitchen" to "bollywood cooking playlist", "Soul food" to "soul playlist"), 16..21),
    Mood("party", "House Party", "Turn it up", Cat.ACTIVITY, Icons.Filled.Celebration, c(0xD946EF), c(0x6D28D9),
        listOf("Party hits" to "party hits playlist", "Bollywood party" to "bollywood party playlist", "Dance" to "dance party playlist", "Throwback party" to "throwback party playlist"), 18..23),

    Mood("wind", "Wind Down", "End the day gently", Cat.NIGHT, Icons.Filled.NightsStay, c(0x8B5CF6), c(0x1E1B4B),
        listOf("Wind down" to "wind down playlist", "Evening acoustic" to "evening acoustic playlist", "Soft indie" to "soft indie playlist", "Slow Hindi" to "slow hindi songs playlist"), 19..23),
    Mood("sleep", "Sleep", "Fall asleep without trying", Cat.NIGHT, Icons.Filled.Bedtime, c(0x312E81), c(0x020617),
        listOf("Sleep music" to "sleep music", "Deep sleep" to "deep sleep music", "Piano sleep" to "sleep piano", "Sleep sounds" to "sleep sounds"), 21..23),
    Mood("latenight", "Late Night", "Quiet hours, honest songs", Cat.NIGHT, Icons.Filled.DarkMode, c(0x7C3AED), c(0x111827),
        listOf("Late night" to "late night playlist", "Night jazz" to "night jazz playlist", "Lo-fi night" to "lofi night playlist", "Alt R&B" to "alternative rnb playlist"), 22..23),
    Mood("meditate", "Meditation", "Stillness, five minutes at a time", Cat.NIGHT, Icons.Filled.Spa, c(0x34D399), c(0x115E59),
        listOf("Meditation" to "meditation music", "Singing bowls" to "singing bowls", "Om chanting" to "om chanting meditation", "Guided calm" to "relaxation music")),

    Mood("rain", "Rain", "Windows, tea, and drizzle", Cat.WEATHER, Icons.Filled.Umbrella, c(0x60A5FA), c(0x1E293B),
        listOf("Rain sounds" to "rain sounds", "Rainy day jazz" to "rainy day jazz", "Monsoon Hindi" to "monsoon hindi songs", "Rainy lo-fi" to "rainy lofi playlist")),
    Mood("summer", "Summer", "Long days, cold drinks", Cat.WEATHER, Icons.Filled.BeachAccess, c(0xFBBF24), c(0xF97316),
        listOf("Summer hits" to "summer hits playlist", "Beach day" to "beach playlist", "Road trip" to "summer road trip playlist", "Tropical" to "tropical house playlist")),
    Mood("winter", "Winter Warmth", "Blanket, cocoa, slow songs", Cat.WEATHER, Icons.Filled.AcUnit, c(0x93C5FD), c(0x4C1D95),
        listOf("Cosy winter" to "cosy winter playlist", "Fireplace" to "fireplace acoustic playlist", "Soft folk" to "soft folk playlist", "Winter jazz" to "winter jazz playlist")),
    Mood("sunrise", "Sunrise", "A gentle start", Cat.WEATHER, Icons.Filled.WbTwilight, c(0xFDBA74), c(0xDB2777),
        listOf("Morning" to "morning playlist", "Gentle wake-up" to "gentle morning acoustic", "Morning raga" to "morning raga", "Fresh start" to "fresh start playlist"), 4..9),
)

fun moodOfTheDay(dayOfYear: Int): Mood = MOODS[dayOfYear % MOODS.size]

/** The scenes that fit the current hour of the day, in a stable order. */
fun forHour(h: Int): List<Mood> = MOODS.filter { h in it.hours && it.hours != 0..23 }

fun greeting(h: Int) = when (h) {
    in 4..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..20 -> "Good evening"
    else -> "Good night"
}
