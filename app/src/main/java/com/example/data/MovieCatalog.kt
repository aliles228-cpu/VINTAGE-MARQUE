package com.example.data

import com.example.R
import com.example.model.MovieFeature

object MovieCatalog {
    val features: List<MovieFeature> = listOf(
        MovieFeature(
            id = "tears_of_steel",
            title = "TEARS OF STEEL",
            releaseYear = "2012",
            retroEditionLabel = "70s SCI-FI MATINEE CUT",
            genre = "Sci-Fi Action",
            rating = "PG-13",
            runtime = "12 min",
            director = "Ian Hubert",
            cast = listOf("Derek de Lint", "Sergio Hasselbaink", "Vanja Rukavina", "Denise Rebergen"),
            tagline = "When memory becomes the final bridge between past and machine.",
            synopsis = "A ragtag squad of warriors and scientists gathers at Amsterdam's Oude Kerk to stage a desperate confrontation with towering robotic forces—attempting to rewrite one pivotal moment from the past before humanity disappears.",
            showtimes = listOf("7:00 PM", "8:15 PM", "9:30 PM", "10:45 PM"),
            posterRes = R.drawable.img_poster_tears_of_steel,
            trailerUrl = "https://archive.org/download/Tears-of-Steel/tears_of_steel_720p.mp4",
            fallbackTrailerUrl = "https://media.xiph.org/tearsofsteel/tears_of_steel_1080p.webm",
            marqueeBlurb = "NOW SHOWING ★ TEARS OF STEEL ★ 70s SCI-FI MATINEE CUT ★ PRESENTED IN 35MM KODACHROME ★ ",
            reelCode = "REEL 01-A"
        ),
        MovieFeature(
            id = "sintel",
            title = "SINTEL",
            releaseYear = "2010",
            retroEditionLabel = "PANAVISION FANTASY",
            genre = "Adventure Fantasy",
            rating = "PG",
            runtime = "15 min",
            director = "Colin Levy",
            cast = listOf("Halina Reijn", "Thom Hoffman"),
            tagline = "A thousand leagues of fire and shadow for a single lost friend.",
            synopsis = "Driven by fierce devotion across frozen ridges and sun-bleached deserts, a lone wanderer searches for the baby dragon she rescued—uncovering a haunting truth awaiting her at the summit.",
            showtimes = listOf("6:30 PM", "7:45 PM", "9:00 PM", "10:15 PM"),
            posterRes = R.drawable.img_poster_sintel,
            trailerUrl = "https://media.w3.org/2010/05/sintel/trailer.mp4",
            fallbackTrailerUrl = "https://download.blender.org/durian/trailer/sintel_trailer-480p.mp4",
            marqueeBlurb = "HELD OVER ★ SINTEL ★ AN EPIC QUEST IN BLAZING TECHNICOLOR ★ DOORS OPEN 6:00 PM ★ ",
            reelCode = "REEL 02-B"
        ),
        MovieFeature(
            id = "elephants_dream",
            title = "ELEPHANTS DREAM",
            releaseYear = "2006",
            retroEditionLabel = "MIDNIGHT NOIR REEL",
            genre = "Surreal Mystery",
            rating = "PG",
            runtime = "11 min",
            director = "Bassam Kurdali",
            cast = listOf("Tygo Gernandt", "Cas Jansen"),
            tagline = "Every gear remembers what the mind tries to forget.",
            synopsis = "Inside an endless mechanical labyrinth of whistling pipes, swinging catwalks, and clockwork monoliths, two travelers clash over whether the colossal machine is a miracle to trust or a labyrinth to escape.",
            showtimes = listOf("8:00 PM", "9:15 PM", "10:30 PM", "11:45 PM"),
            posterRes = R.drawable.img_poster_elephants_dream,
            trailerUrl = "https://archive.org/download/ElephantsDream/ed_1024_512kb.mp4",
            fallbackTrailerUrl = null,
            marqueeBlurb = "MIDNIGHT SHOW ★ ELEPHANTS DREAM ★ SURREAL CLOCKWORK MYSTERY ★ ADMIT ONE • BIJOU '77 ★ ",
            reelCode = "REEL 03-C"
        ),
        MovieFeature(
            id = "big_buck_bunny",
            title = "BIG BUCK BUNNY",
            releaseYear = "2008",
            retroEditionLabel = "SATURDAY CARTOON FEATURE",
            genre = "Animated Comedy",
            rating = "G",
            runtime = "10 min",
            director = "Sacha Goedegebure",
            cast = listOf("The Forest Ensemble"),
            tagline = "Don't wake the gentle giant of the sunny meadow.",
            synopsis = "A peaceful spring morning turns hilariously chaotic when three mischievous woodland bullies interrupt a kind-hearted giant rabbit's quiet afternoon—sparking an inventive slapstick showdown.",
            showtimes = listOf("1:30 PM", "3:00 PM", "4:30 PM", "6:00 PM"),
            posterRes = R.drawable.img_poster_big_buck_bunny,
            trailerUrl = "https://media.w3.org/2010/05/bunny/trailer.mp4",
            fallbackTrailerUrl = "https://archive.org/download/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4",
            marqueeBlurb = "MATINEE LAUGH RIOT ★ BIG BUCK BUNNY ★ FULL COLOR CARTOON FEATURE ★ POPCORN & SODAS IN LOBBY ★ ",
            reelCode = "REEL 04-D"
        )
    )
}
