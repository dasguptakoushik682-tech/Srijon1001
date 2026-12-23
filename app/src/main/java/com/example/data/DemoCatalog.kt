package com.example.data

object DemoCatalog {

    const val DEFAULT_INSTRUCTOR = "Resident Guitarist (Editable Profile)"
    const val DEFAULT_SUPREME_LIVE_DURATION = "Live-class access duration to be confirmed"

    val membershipPlans: List<MembershipPlan> = listOf(
        MembershipPlan(
            tier = MembershipTier.BASIC,
            tagline = "Build rock-solid acoustic & electric fundamentals from day one.",
            includesHeader = null,
            curriculum = listOf(
                "Introduction to acoustic guitar",
                "Introduction to electric guitar",
                "Guitar parts and strings",
                "Correct guitar holding techniques",
                "Guitar tuning",
                "Basic musical notes",
                "Finger placement",
                "Basic major chords",
                "Basic minor chords",
                "Basic strumming patterns",
                "Simple rhythm exercises",
                "Chord switching",
                "Guitar tablature introduction",
                "Beginner songs",
                "Basic finger exercises"
            ),
            benefits = listOf(
                "Beginner recorded courses",
                "Practice materials",
                "Learning progress tracking",
                "Beginner exercises"
            ),
            liveAccessNote = "LIVE CLASSES: NOT INCLUDED"
        ),
        MembershipPlan(
            tier = MembershipTier.STANDARD,
            tagline = "Bridge the gap to barre chords, scales, rhythm, and lead foundations.",
            includesHeader = "Includes everything in BASIC plus:",
            curriculum = listOf(
                "Advanced open chords",
                "Barre chords",
                "Power chords",
                "Intermediate strumming",
                "Fingerpicking",
                "Major scales",
                "Minor scales",
                "Pentatonic scales",
                "Chord progressions",
                "Hammer-ons",
                "Pull-offs",
                "Guitar slides",
                "Rhythm guitar",
                "Introduction to lead guitar",
                "Ear training",
                "Intermediate songs",
                "Intermediate music theory"
            ),
            benefits = listOf(
                "All BASIC recorded courses",
                "Intermediate recorded courses",
                "Downloadable learning resources",
                "Practice tracking",
                "Learning progress dashboard"
            ),
            liveAccessNote = "LIVE CLASSES: NOT INCLUDED"
        ),
        MembershipPlan(
            tier = MembershipTier.NOBEL,
            tagline = "Master expressive lead guitar, blues, rock, and improvisation with live coaching.",
            includesHeader = "Includes everything in BASIC and STANDARD plus:",
            curriculum = listOf(
                "Advanced fingerstyle guitar",
                "Advanced chord progressions",
                "Major and minor scale mastery",
                "Guitar modes introduction",
                "Alternate picking",
                "String bending",
                "Vibrato",
                "Lead guitar solos",
                "Guitar improvisation",
                "Blues guitar",
                "Rock guitar",
                "Advanced rhythm guitar",
                "Advanced music theory",
                "Advanced ear training",
                "Guitar tone and effects",
                "Original melody creation",
                "Songwriting fundamentals",
                "Advanced song performances"
            ),
            benefits = listOf(
                "All BASIC & STANDARD recorded courses",
                "2 LIVE GUITAR CLASSES EVERY WEEK",
                "Scheduled online acoustic & electric lessons",
                "Interactive instructor Q&A & guided practice"
            ),
            liveAccessNote = "EXCLUSIVE: 2 Live Classes / Week (while subscription stays active)"
        ),
        MembershipPlan(
            tier = MembershipTier.SUPREME,
            tagline = "Lifetime recorded-course mastery with pro studio production & live mentorship.",
            includesHeader = "Includes all recorded courses from BASIC, STANDARD, and NOBEL plus:",
            curriculum = listOf(
                "Professional guitar techniques",
                "Advanced lead guitar mastery",
                "High-speed alternate picking",
                "Sweep picking",
                "Advanced legato",
                "Advanced fingerstyle arrangements",
                "Jazz chords",
                "Advanced harmony",
                "Advanced improvisation",
                "Complex rhythms",
                "Professional guitar solo composition",
                "Songwriting",
                "Music composition",
                "Original guitar arrangements",
                "Advanced music theory",
                "Professional ear training",
                "Guitar recording",
                "Music production fundamentals",
                "Stage performance",
                "Playing with a live band",
                "Developing a personal musical style",
                "Professional music portfolio creation",
                "Original guitar performance project"
            ),
            benefits = listOf(
                "Lifetime access to included recorded courses",
                "Professional-level recorded lessons & materials",
                "Exclusive workshops",
                "3 LIVE GUITAR CLASSES EVERY WEEK (configured benefit period)"
            ),
            liveAccessNote = "EXCLUSIVE: 3 Live Classes / Week · $DEFAULT_SUPREME_LIVE_DURATION"
        )
    )

    val sampleCourses: List<Course> = listOf(
        Course(
            id = "course_basic_acoustic",
            title = "Acoustic Ignition: First Chords & Rhythm",
            description = "Master holding posture, tuning, open major/minor chords, clean switches, and your first acoustic strumming grooves.",
            category = CourseCategory.ACOUSTIC,
            difficulty = SkillLevel.BEGINNER,
            instructor = DEFAULT_INSTRUCTOR,
            requiredTier = MembershipTier.BASIC,
            durationLabel = "4h 15m",
            isAcousticArt = true,
            modules = listOf(
                CourseModule(
                    id = "m_ba_1",
                    title = "Module 1 · Getting Started",
                    lessons = listOf(
                        LessonItem("l_ba_1", "Anatomy, Strings & Holding Posture", "12:10", "Learn acoustic & electric parts, string names (EADGBE), and relaxed ergonomic posture.", "Posture Checklist PDF (Demo)", isPreview = true),
                        LessonItem("l_ba_2", "Standard Tuning & Musical Notes", "10:45", "Tune accurately by ear and tuner while mapping the natural musical alphabet on each string.", "Tuning Reference Sheet (Demo)", isPreview = true),
                        LessonItem("l_ba_3", "Clean Finger Placement Exercise", "14:20", "Build fingertip accuracy near the frets with zero buzz.", "Warmup Tab PDF (Demo)")
                    )
                ),
                CourseModule(
                    id = "m_ba_2",
                    title = "Module 2 · Essential Open Chords",
                    lessons = listOf(
                        LessonItem("l_ba_4", "Major Trio: G, C & D Chords", "18:30", "Shape bright open major chords and practice 1-minute clean transitions.", "Chord Transition Tracker (Demo)"),
                        LessonItem("l_ba_5", "Minor Moods: Em, Am & Dm", "15:05", "Add emotional minor voicings to unlock dozens of beginner songs.", "Beginner Songbook PDF (Demo)"),
                        LessonItem("l_ba_6", "Strumming Patterns & Tab Reading", "19:40", "Lock in 4/4 down-up strumming grooves and read guitar tablature with confidence.", "Rhythm Practice Backing Loop")
                    )
                )
            )
        ),
        Course(
            id = "course_basic_electric",
            title = "Electric Foundations: Tone & Power Basics",
            description = "Understand pickups, amp controls, muting noise, reading tabs, and building clean picking control on electric guitar.",
            category = CourseCategory.ELECTRIC,
            difficulty = SkillLevel.BEGINNER,
            instructor = DEFAULT_INSTRUCTOR,
            requiredTier = MembershipTier.BASIC,
            durationLabel = "3h 50m",
            isAcousticArt = false,
            modules = listOf(
                CourseModule(
                    id = "m_be_1",
                    title = "Module 1 · Electric Setup",
                    lessons = listOf(
                        LessonItem("l_be_1", "Pickups, Volume & First Clean Tone", "11:25", "Balance neck and bridge pickups for warm rhythm and crisp riffs.", "Amp Dial Guide PDF (Demo)", isPreview = true),
                        LessonItem("l_be_2", "Right-Hand Picking & Palm Muting Intro", "16:15", "Eliminate unwanted string hum and dial in tight rhythmic articulation.", "Picking Exercise Tab (Demo)")
                    )
                ),
                CourseModule(
                    id = "m_be_2",
                    title = "Module 2 · First Riffs",
                    lessons = listOf(
                        LessonItem("l_be_3", "Single-Note Finger Independence", "14:50", "Develop coordination across frets 1–4 using a steady metronome pulse.", "Spider Exercise Sheet (Demo)"),
                        LessonItem("l_be_4", "Simple Two-Chord Rock & Pop Grooves", "17:40", "Apply your chord switching and rhythm timing over a drum track.", "Drum Loop 85 BPM (Demo)")
                    )
                )
            )
        ),
        Course(
            id = "course_std_barre_finger",
            title = "Barre Chords, Fingerpicking & Scales",
            description = "Unlock the entire fretboard with F/Bm barre shapes, power chords, acoustic fingerpicking patterns, and pentatonic fluency.",
            category = CourseCategory.ACOUSTIC,
            difficulty = SkillLevel.INTERMEDIATE,
            instructor = DEFAULT_INSTRUCTOR,
            requiredTier = MembershipTier.STANDARD,
            durationLabel = "6h 40m",
            isAcousticArt = true,
            modules = listOf(
                CourseModule(
                    id = "m_st_1",
                    title = "Module 1 · Strength & Voicings",
                    lessons = listOf(
                        LessonItem("l_st_1", "Zero-Strain F Major & B Minor Barres", "21:10", "Use arm leverage and subtle index roll rather than squeezing your thumb.", "Barre Drill Schedule (Demo)"),
                        LessonItem("l_st_2", "Travis & Arpeggio Fingerpicking", "23:00", "Coordinate thumb bass patterns with expressive treble melodies.", "Fingerpicking Tab Pack (Demo)")
                    )
                ),
                CourseModule(
                    id = "m_st_2",
                    title = "Module 2 · Scale & Legato Bridge",
                    lessons = listOf(
                        LessonItem("l_st_3", "Major, Minor & Minor Pentatonic Maps", "24:45", "Connect box shapes seamlessly across the fretboard.", "Scale Diagram Poster (Demo)"),
                        LessonItem("l_st_4", "Hammer-Ons, Pull-Offs & Slides", "19:30", "Add fluid vocal phrasing to rhythm fills and starter lead lines.", "Legato Study PDF (Demo)")
                    )
                )
            )
        ),
        Course(
            id = "course_std_theory",
            title = "Practical Guitar Theory & Ear Training",
            description = "Decode intervals, chord progressions, diatonic harmony, and train your ears to figure out songs and solos faster.",
            category = CourseCategory.THEORY,
            difficulty = SkillLevel.INTERMEDIATE,
            instructor = DEFAULT_INSTRUCTOR,
            requiredTier = MembershipTier.STANDARD,
            durationLabel = "5h 10m",
            isAcousticArt = false,
            modules = listOf(
                CourseModule(
                    id = "m_th_1",
                    title = "Module 1 · Fretboard Harmony",
                    lessons = listOf(
                        LessonItem("l_th_1", "The I–V–vi–IV & Blues Progressions", "18:20", "Recognize core musical formulas in pop, acoustic, and rock.", "Progression Map PDF (Demo)"),
                        LessonItem("l_th_2", "Interval Ear Training Lab", "20:05", "Hear thirds, fifths, and octave leaps straight off the neck.", "Ear Drill Audio Notes (Demo)")
                    )
                )
            )
        ),
        Course(
            id = "course_nobel_lead",
            title = "Lead Guitar Lab: Bending, Vibrato & Blues",
            description = "Command expressive string bending, wide singing vibrato, guitar modes, alternate picking, tone effects, and soaring improvisation.",
            category = CourseCategory.LEAD,
            difficulty = SkillLevel.ADVANCED,
            instructor = DEFAULT_INSTRUCTOR,
            requiredTier = MembershipTier.NOBEL,
            durationLabel = "8h 25m",
            isAcousticArt = false,
            modules = listOf(
                CourseModule(
                    id = "m_nb_1",
                    title = "Module 1 · Expressive Voice",
                    lessons = listOf(
                        LessonItem("l_nb_1", "Pitch-Perfect Whole-Step Bends & Vibrato", "25:40", "Develop trademark sustain and vocal emotion with wrist-driven control.", "Bending Intonation Drills (Demo)"),
                        LessonItem("l_nb_2", "Dorian, Mixolydian & Modal Colors", "27:15", "Escape box playing by targeting chord tones over backing jams.", "Modal Backing Pack (Demo)")
                    )
                ),
                CourseModule(
                    id = "m_nb_2",
                    title = "Module 2 · Tone & Improvisation",
                    lessons = listOf(
                        LessonItem("l_nb_3", "Overdrive, Delay & Reverb Signal Chains", "22:30", "Craft studio-ready rock and ambient blues presets.", "Tone Chain Guide (Demo)"),
                        LessonItem("l_nb_4", "Building a Complete Blues-Rock Solo", "29:10", "Shape tension, motifs, call-and-response, and climax.", "Live Backing Track in Am (Demo)")
                    )
                )
            )
        ),
        Course(
            id = "course_supreme_pro",
            title = "Supreme Virtuoso: Speed, Jazz & Production",
            description = "Pro-level alternate picking, sweep picking, legato cascades, jazz harmony, guitar recording, production, and stage portfolio mastery.",
            category = CourseCategory.ELECTRIC,
            difficulty = SkillLevel.PRO,
            instructor = DEFAULT_INSTRUCTOR,
            requiredTier = MembershipTier.SUPREME,
            durationLabel = "14h 50m",
            isAcousticArt = false,
            modules = listOf(
                CourseModule(
                    id = "m_sp_1",
                    title = "Module 1 · Elite Technique",
                    lessons = listOf(
                        LessonItem("l_sp_1", "High-Speed Alternate & Sweep Picking", "31:20", "Synchronize right-hand pick slanting with clean left-hand muting.", "16th-Note Speed Tabs (Demo)"),
                        LessonItem("l_sp_2", "Advanced Legato & Odd-Meter Rhythms", "28:45", "Flow effortlessly across 5/4, 7/8, and hybrid-picked runs.", "Complex Rhythm Workbook (Demo)")
                    )
                ),
                CourseModule(
                    id = "m_sp_2",
                    title = "Module 2 · Recording & Performance",
                    lessons = listOf(
                        LessonItem("l_sp_3", "DI Capture, Mic Placement & Mixing Basics", "26:50", "Record punchy stereo acoustic and electric guitars at home.", "Production Session Checklist (Demo)"),
                        LessonItem("l_sp_4", "Original Arrangement & Portfolio Project", "34:00", "Compose, perform, and polish a flagship showcase piece.", "Portfolio Rubric PDF (Demo)")
                    )
                )
            )
        )
    )

    val sampleLiveClasses: List<LiveClassItem> = listOf(
        LiveClassItem(
            id = "live_blues_clinic",
            title = "Blues Bending & Call-and-Response Jam",
            instructor = DEFAULT_INSTRUCTOR,
            category = "Electric Lead",
            scheduledLabel = "Thu · 7:00 PM (Local Time)",
            durationMinutes = 60,
            eligibleTier = MembershipTier.NOBEL,
            maxSeats = 20,
            bookedSeats = 14
        ),
        LiveClassItem(
            id = "live_acoustic_groove",
            title = "Acoustic Fingerstyle Arrangement Lab",
            instructor = DEFAULT_INSTRUCTOR,
            category = "Acoustic",
            scheduledLabel = "Sat · 6:30 PM (Local Time)",
            durationMinutes = 75,
            eligibleTier = MembershipTier.NOBEL,
            maxSeats = 25,
            bookedSeats = 19
        ),
        LiveClassItem(
            id = "live_supreme_shred",
            title = "Sweep Picking & Solo Composition Masterclass",
            instructor = DEFAULT_INSTRUCTOR,
            category = "Pro Workshop",
            scheduledLabel = "Sun · 8:00 PM (Local Time)",
            durationMinutes = 90,
            eligibleTier = MembershipTier.SUPREME,
            maxSeats = 12,
            bookedSeats = 9
        ),
        LiveClassItem(
            id = "live_supreme_prod",
            title = "Home Studio Guitar Recording & Tone Clinic",
            instructor = DEFAULT_INSTRUCTOR,
            category = "Production",
            scheduledLabel = "Tue · 7:30 PM (Local Time)",
            durationMinutes = 60,
            eligibleTier = MembershipTier.SUPREME,
            maxSeats = 15,
            bookedSeats = 15
        )
    )

    val chords: List<ChordDefinition> = listOf(
        ChordDefinition("C Major", "Major", listOf(-1, 3, 2, 0, 1, 0), listOf(0, 3, 2, 0, 1, 0), instructions = "Arch fingers high so the open G and high E strings ring clearly. Mute the low E string."),
        ChordDefinition("G Major", "Major", listOf(3, 2, 0, 0, 0, 3), listOf(2, 1, 0, 0, 0, 3), instructions = "Strum all 6 strings. Keep thumb behind the neck for crisp middle open strings."),
        ChordDefinition("D Major", "Major", listOf(-1, -1, 0, 2, 3, 2), listOf(0, 0, 0, 1, 3, 2), instructions = "Strum from the open D string down. Avoid hitting the top two bass strings."),
        ChordDefinition("E Major", "Major", listOf(0, 2, 2, 1, 0, 0), listOf(0, 2, 3, 1, 0, 0), instructions = "Full resonant 6-string voicing — anchor your index on the 1st fret of G."),
        ChordDefinition("A Major", "Major", listOf(-1, 0, 2, 2, 2, 0), listOf(0, 0, 1, 2, 3, 0), instructions = "Tuck fingers tightly behind the 2nd fret so the high E rings cleanly."),
        ChordDefinition("E Minor", "Minor", listOf(0, 2, 2, 0, 0, 0), listOf(0, 2, 3, 0, 0, 0), instructions = "Easiest open chord to start with. Great for rhythm and strumming endurance."),
        ChordDefinition("A Minor", "Minor", listOf(-1, 0, 2, 2, 1, 0), listOf(0, 0, 2, 3, 1, 0), instructions = "Warm, melancholic sound. Same shape as E Major moved down one string."),
        ChordDefinition("D Minor", "Minor", listOf(-1, -1, 0, 2, 3, 1), listOf(0, 0, 0, 2, 3, 1), instructions = "Keep index finger on fret 1 of high E while arching ring finger over it."),
        ChordDefinition("F Barre", "Barre", listOf(1, 3, 3, 2, 1, 1), listOf(1, 3, 4, 2, 1, 1), startFret = 1, barreFret = 1, instructions = "Roll your index finger slightly onto its bony side across fret 1. Pull back gently with your fretting arm."),
        ChordDefinition("B Minor", "Barre", listOf(-1, 2, 4, 4, 3, 2), listOf(0, 1, 3, 4, 2, 1), startFret = 1, barreFret = 2, instructions = "Barre strings 1–5 at the 2nd fret and mute the low E with your index fingertip."),
        ChordDefinition("G5 Power", "Power", listOf(3, 5, 5, -1, -1, -1), listOf(1, 3, 4, 0, 0, 0), startFret = 3, instructions = "Essential rock/electric chord. Mute the top three strings lightly with your index finger."),
        ChordDefinition("B7", "7th", listOf(-1, 2, 1, 2, 0, 2), listOf(0, 2, 1, 3, 0, 4), instructions = "Classic blues turnaround chord. Keep the open B string ringing between fingers.")
    )

    val portfolioItems: List<PortfolioItem> = listOf(
        PortfolioItem("pf_1", "Midnight Neon Solo (Sample)", "Electric Performance", "03:42", "Atmospheric minor lead showcase featuring slow bends, reverb swells, and high-gain climax. Placeholder demo entry.", isElectric = true),
        PortfolioItem("pf_2", "Twilight Fingerstyle Study (Sample)", "Acoustic Performance", "02:55", "Percussive acoustic groove blending open tunings and harmonic accents. Replace with real video embed in production.", isElectric = false),
        PortfolioItem("pf_3", "Purple Horizon Riff Suite (Sample)", "Original Composition", "04:18", "Original melodic rock progression built with layered rhythm guitars and modal lead phrasing.", isElectric = true),
        PortfolioItem("pf_4", "Live Lounge Unplugged Set (Sample)", "Concert Highlight", "05:10", "Intimate acoustic live session excerpt. Connect YouTube/Vimeo embed URL once live.", isElectric = false)
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem(
            "Do I need prior experience to join BASIC?",
            "No prior experience is needed. BASIC walks step-by-step from guitar parts, holding posture, and tuning to your first chords, tabs, and beginner songs."
        ),
        FaqItem(
            "Which memberships include live guitar classes?",
            "Live classes are exclusive to NOBEL (2 live classes every week while subscription stays active) and SUPREME (3 live classes every week during the admin-configured benefit period)."
        ),
        FaqItem(
            "Is SUPREME live-class access lifetime?",
            "SUPREME includes lifetime access to all included recorded courses. Live-class access duration is configurable by the administrator and currently shows: 'Live-class access duration to be confirmed' until finalized."
        ),
        FaqItem(
            "Are payments live in this app right now?",
            "No. Razorpay server-side verification and webhook processing are not configured in this build, so checkout displays a clearly labeled Demo Mode preview without charging cards or granting paid server access."
        ),
        FaqItem(
            "How does membership upgrade/downgrade work?",
            "In production, higher tiers unlock all lower-tier recorded courses immediately after verified Razorpay confirmation. SUPREME is a one-time purchase with no monthly renewal. Downgrades take effect at the end of the active billing cycle."
        ),
        FaqItem(
            "Do I need an account to explore the Practice Studio?",
            "You can use the Chord Library, Audio Metronome, and Practice Timer right away in Demo Mode. Sign in with Google to save your practice logs, lesson progress, and profile to Firestore."
        )
    )

    val sampleCoupons: List<CouponItem> = listOf(
        CouponItem("FIRSTCHORD", "15% Off First Month", "BASIC / STANDARD", "DEMO SAMPLE"),
        CouponItem("NOBELPRO", "₹300 Off Launch", "NOBEL", "DEMO SAMPLE"),
        CouponItem("SUPREME1K", "₹1,000 Off Lifetime", "SUPREME", "DEMO SAMPLE")
    )

    val sampleNotifications: List<DemoNotification> = listOf(
        DemoNotification("n1", "Welcome to Guitarverse (Demo)", "Explore acoustic & electric tracks or try the real-audio metronome in Practice Studio.", "In-App Only", "Just now"),
        DemoNotification("n2", "Email Delivery Notice", "Transactional email provider is not configured. Payment, renewal, and class reminders appear in-app only.", "System Status", "Config info"),
        DemoNotification("n3", "Live Class Eligibility", "NOBEL grants 2 live classes/week; SUPREME grants 3 live classes/week (duration TBD by admin).", "Membership Rule", "Active policy")
    )

    val initialDemoSessions: List<PracticeSessionItem> = listOf(
        PracticeSessionItem("ds_1", "Chord Switching", 900, 80, "G–C–D–Em clean transitions", "Sample log"),
        PracticeSessionItem("ds_2", "Pentatonic Shapes", 1200, 100, "Alternate picking down/up accuracy", "Sample log")
    )
}
