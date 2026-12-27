package com.gymlog.app.data.local

object SeedData {

    data class RoutineTemplateExercise(
        val exerciseName: String,
        val sets: Int,
        val reps: String,
        val restSeconds: Int,
        val supersetGroup: Int? = null,
        val notes: String = ""
    )

    data class RoutineTemplate(
        val name: String,
        val notes: String,
        val dayOfWeek: Int?,
        val exercises: List<RoutineTemplateExercise>
    )

    fun defaultExercises(): List<ExerciseEntity> = listOf(
        // CHEST
        ExerciseEntity(
            name = "Barbell Bench Press",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "TRICEPS,SHOULDERS",
            equipment = Equipment.BARBELL,
            instructions = "Retract shoulder blades, arch slightly, feet planted. Lower bar to mid-chest with elbows ~45°, pause briefly, and press straight up."
        ),
        ExerciseEntity(
            name = "Incline Barbell Bench Press",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "SHOULDERS,TRICEPS",
            equipment = Equipment.BARBELL,
            instructions = "Set bench to 30°. Lower bar to upper chest just below the collarbone, keeping forearms vertical, then drive up."
        ),
        ExerciseEntity(
            name = "Dumbbell Bench Press",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "TRICEPS,SHOULDERS",
            equipment = Equipment.DUMBBELL,
            instructions = "Lower dumbbells outside your chest for a deep stretch. Press up and slightly inward without banging the bells together."
        ),
        ExerciseEntity(
            name = "Incline Dumbbell Press",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "SHOULDERS,TRICEPS",
            equipment = Equipment.DUMBBELL,
            instructions = "Set bench to 30–45°. Keep elbows tucked slightly under the shoulders and press through a full controlled range."
        ),
        ExerciseEntity(
            name = "Cable Chest Fly",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "SHOULDERS",
            equipment = Equipment.CABLE,
            instructions = "Step forward into a staggered stance. With a soft elbow bend, bring handles together in front of your chest and squeeze."
        ),
        ExerciseEntity(
            name = "Pec Deck Machine",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "SHOULDERS",
            equipment = Equipment.MACHINE,
            instructions = "Adjust seat so handles align with mid-chest. Squeeze arms together smoothly, hold for 1 second, and control the return."
        ),
        ExerciseEntity(
            name = "Chest Press Machine",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "TRICEPS,SHOULDERS",
            equipment = Equipment.MACHINE,
            instructions = "Keep upper back pinned against the pad. Press forward smoothly without locking out violently."
        ),
        ExerciseEntity(
            name = "Push-Up",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "TRICEPS,SHOULDERS,CORE",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Brace core into a straight line. Lower chest close to the floor with elbows angled ~45° and push back to the top."
        ),
        ExerciseEntity(
            name = "Dip (Chest Lean)",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = "TRICEPS,SHOULDERS",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Lean torso forward slightly and flare elbows mildly. Lower until shoulders sit just below elbows, then press up."
        ),

        // BACK
        ExerciseEntity(
            name = "Deadlift",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "LEGS,GLUTES,CORE",
            equipment = Equipment.BARBELL,
            instructions = "Bar over mid-foot, hinge down, grip just outside legs, flatten spine, brace hard, and push the floor away to stand tall."
        ),
        ExerciseEntity(
            name = "Barbell Bent-Over Row",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "BICEPS,CORE",
            equipment = Equipment.BARBELL,
            instructions = "Hinge torso to ~45° with neutral spine. Pull bar to lower ribs, driving elbows back and squeezing shoulder blades."
        ),
        ExerciseEntity(
            name = "Lat Pulldown",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "BICEPS",
            equipment = Equipment.CABLE,
            instructions = "Lean back slightly with chest tall. Pull bar toward upper chest by driving elbows down toward your hips."
        ),
        ExerciseEntity(
            name = "Seated Cable Row",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "BICEPS,SHOULDERS",
            equipment = Equipment.CABLE,
            instructions = "Sit tall with slight knee bend. Pull handle to lower abdomen while squeezing scapulae together; control the stretch."
        ),
        ExerciseEntity(
            name = "One-Arm Dumbbell Row",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "BICEPS,CORE",
            equipment = Equipment.DUMBBELL,
            instructions = "Support one hand on a bench with flat back. Row the dumbbell in an arc toward your hip, minimizing torso twist."
        ),
        ExerciseEntity(
            name = "Pull-Up",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "BICEPS,CORE",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Start from a dead hang with shoulders engaged. Pull chin over the bar by driving elbows down, then lower under control."
        ),
        ExerciseEntity(
            name = "Chin-Up",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "BICEPS",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Underhand shoulder-width grip. Pull chest toward the bar, pause at top, and lower smoothly."
        ),
        ExerciseEntity(
            name = "Chest-Supported Machine Row",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "BICEPS,SHOULDERS",
            equipment = Equipment.MACHINE,
            instructions = "Keep chest firmly on the pad. Drive elbows straight back, hold briefly, and let shoulders protract on the stretch."
        ),
        ExerciseEntity(
            name = "Face Pull",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "SHOULDERS",
            equipment = Equipment.CABLE,
            instructions = "Set rope at upper chest height. Pull toward forehead while externally rotating wrists so thumbs point backward."
        ),
        ExerciseEntity(
            name = "T-Bar Row",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "BICEPS,CORE",
            equipment = Equipment.BARBELL,
            instructions = "Hinge at hips with braced core. Pull handles to lower chest and avoid jerking up with your lower back."
        ),
        ExerciseEntity(
            name = "Straight-Arm Pulldown",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = "CORE",
            equipment = Equipment.CABLE,
            instructions = "Slight hinge, almost straight arms. Sweep bar down in an arc to your thighs using strictly your lats."
        ),

        // SHOULDERS
        ExerciseEntity(
            name = "Overhead Barbell Press",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = "TRICEPS,CORE",
            equipment = Equipment.BARBELL,
            instructions = "Brace glutes and abs. Press bar straight overhead from upper chest, pushing head slightly through at lockout."
        ),
        ExerciseEntity(
            name = "Seated Dumbbell Shoulder Press",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = "TRICEPS",
            equipment = Equipment.DUMBBELL,
            instructions = "Sit on a high-incline bench (~80°). Press dumbbells smoothly overhead, stopping just before elbows slam straight."
        ),
        ExerciseEntity(
            name = "Dumbbell Lateral Raise",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = "",
            equipment = Equipment.DUMBBELL,
            instructions = "Slight forward lean, soft elbows. Lead with your elbows to raise bells out to shoulder height, then lower slowly."
        ),
        ExerciseEntity(
            name = "Cable Lateral Raise",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = "",
            equipment = Equipment.CABLE,
            instructions = "Cable behind or in front of body at wrist height. Sweep arm outward for constant tension across the full arc."
        ),
        ExerciseEntity(
            name = "Rear Delt Fly (Dumbbell)",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = "BACK",
            equipment = Equipment.DUMBBELL,
            instructions = "Hinge forward until torso is nearly parallel to the floor. Raise bells out to the sides squeezing rear delts."
        ),
        ExerciseEntity(
            name = "Reverse Pec Deck",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = "BACK",
            equipment = Equipment.MACHINE,
            instructions = "Face the pad, grip neutral handles at shoulder level, and sweep arms back without shrugging traps."
        ),
        ExerciseEntity(
            name = "Arnold Press",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = "TRICEPS",
            equipment = Equipment.DUMBBELL,
            instructions = "Start with palms facing you at chin level. Rotate palms outward as you press overhead, reverse on the way down."
        ),
        ExerciseEntity(
            name = "Shoulder Press Machine",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = "TRICEPS",
            equipment = Equipment.MACHINE,
            instructions = "Align handles near ear height. Press smoothly overhead while keeping head and lower back against the pad."
        ),

        // BICEPS
        ExerciseEntity(
            name = "Barbell Curl",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = "",
            equipment = Equipment.BARBELL,
            instructions = "Pin elbows at your sides and curl the bar smoothly without swinging your hips. Lower over 2 seconds."
        ),
        ExerciseEntity(
            name = "EZ-Bar Curl",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = "",
            equipment = Equipment.BARBELL,
            instructions = "Grip the angled inner/outer bends to reduce wrist strain. Curl up smoothly and squeeze at the top."
        ),
        ExerciseEntity(
            name = "Incline Dumbbell Curl",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = "",
            equipment = Equipment.DUMBBELL,
            instructions = "Set bench to 45–60°, letting arms hang vertically behind torso for a deep stretch. Curl without drifting elbows forward."
        ),
        ExerciseEntity(
            name = "Hammer Curl",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = "",
            equipment = Equipment.DUMBBELL,
            instructions = "Neutral thumbs-up grip. Curl dumbbells straight up keeping wrists rigid and elbows tucked."
        ),
        ExerciseEntity(
            name = "Preacher Curl",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = "",
            equipment = Equipment.MACHINE,
            instructions = "Lock upper arms flat against the pad. Curl smoothly without bouncing out of the stretched bottom position."
        ),
        ExerciseEntity(
            name = "Cable Bicep Curl",
            primaryMuscle = MuscleGroup.BICEPS,
            secondaryMuscles = "",
            equipment = Equipment.CABLE,
            instructions = "Stand tall holding straight/EZ bar attachment at low pulley. Keep elbows pinned and curl to chest height."
        ),

        // TRICEPS
        ExerciseEntity(
            name = "Cable Triceps Pushdown",
            primaryMuscle = MuscleGroup.TRICEPS,
            secondaryMuscles = "",
            equipment = Equipment.CABLE,
            instructions = "Elbows pinned by your ribs. Extend forearms straight down and squeeze hard at lockout."
        ),
        ExerciseEntity(
            name = "Overhead Cable Triceps Extension",
            primaryMuscle = MuscleGroup.TRICEPS,
            secondaryMuscles = "",
            equipment = Equipment.CABLE,
            instructions = "Face away from pulley with rope overhead. Bend elbows fully for a long-head stretch, then extend cleanly."
        ),
        ExerciseEntity(
            name = "Skull Crusher",
            primaryMuscle = MuscleGroup.TRICEPS,
            secondaryMuscles = "",
            equipment = Equipment.BARBELL,
            instructions = "Angle upper arms slightly back. Lower EZ-bar smoothly toward forehead/behind head, then extend back up."
        ),
        ExerciseEntity(
            name = "Close-Grip Bench Press",
            primaryMuscle = MuscleGroup.TRICEPS,
            secondaryMuscles = "CHEST,SHOULDERS",
            equipment = Equipment.BARBELL,
            instructions = "Grip roughly shoulder-width. Keep elbows tucked closer to ribs and lower to lower chest."
        ),
        ExerciseEntity(
            name = "Dumbbell Overhead Extension",
            primaryMuscle = MuscleGroup.TRICEPS,
            secondaryMuscles = "",
            equipment = Equipment.DUMBBELL,
            instructions = "Hold one dumbbell overhead with both hands (or one arm at a time). Lower behind head keeping elbows pointed forward."
        ),
        ExerciseEntity(
            name = "Triceps Dip",
            primaryMuscle = MuscleGroup.TRICEPS,
            secondaryMuscles = "CHEST,SHOULDERS",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Keep torso upright and elbows tucked back. Lower to 90° elbow bend and drive to full extension."
        ),

        // LEGS
        ExerciseEntity(
            name = "Barbell Back Squat",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "GLUTES,CORE",
            equipment = Equipment.BARBELL,
            instructions = "Bar on upper traps, brace core, sit between your hips keeping knees tracking over toes. Hit parallel or below and drive up."
        ),
        ExerciseEntity(
            name = "Front Squat",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "GLUTES,CORE",
            equipment = Equipment.BARBELL,
            instructions = "Keep elbows high and torso upright. Descend smoothly keeping heels down and stand up driving knees forward."
        ),
        ExerciseEntity(
            name = "Leg Press",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "GLUTES",
            equipment = Equipment.MACHINE,
            instructions = "Keep lower back pressed against seat pad. Lower sled as deep as hips stay pinned, then press without locking knees hard."
        ),
        ExerciseEntity(
            name = "Romanian Deadlift (Barbell)",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "GLUTES,BACK",
            equipment = Equipment.BARBELL,
            instructions = "Soft knee bend, slide bar close down thighs pushing hips straight back. Stop when hamstrings reach full stretch, then hinge up."
        ),
        ExerciseEntity(
            name = "Romanian Deadlift (Dumbbell)",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "GLUTES,BACK",
            equipment = Equipment.DUMBBELL,
            instructions = "Hold dumbbells tight to your legs. Hinge hips backward with flat spine until deep hamstring stretch, then squeeze glutes up."
        ),
        ExerciseEntity(
            name = "Bulgarian Split Squat",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "GLUTES",
            equipment = Equipment.DUMBBELL,
            instructions = "Rear foot elevated on bench. Lower straight down keeping front heel planted, then drive through mid-foot."
        ),
        ExerciseEntity(
            name = "Walking Lunge",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "GLUTES",
            equipment = Equipment.DUMBBELL,
            instructions = "Take controlled medium strides, letting back knee gently kiss the floor before pushing forward into the next rep."
        ),
        ExerciseEntity(
            name = "Leg Extension",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "",
            equipment = Equipment.MACHINE,
            instructions = "Align knee pivot with machine axis. Extend legs smoothly, squeeze quads at the top for 1 second, and lower slowly."
        ),
        ExerciseEntity(
            name = "Seated Leg Curl",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "",
            equipment = Equipment.MACHINE,
            instructions = "Lock lap pad firmly over thighs. Curl heels down and back under the seat, then control the return to full stretch."
        ),
        ExerciseEntity(
            name = "Lying Leg Curl",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "",
            equipment = Equipment.MACHINE,
            instructions = "Keep hips glued down into the bench. Curl pad toward glutes smoothly without arching your lower back."
        ),
        ExerciseEntity(
            name = "Standing Calf Raise",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "",
            equipment = Equipment.MACHINE,
            instructions = "Pause 1–2 seconds in the full bottom stretch, then drive high onto big toes and hold briefly at top."
        ),
        ExerciseEntity(
            name = "Seated Calf Raise",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "",
            equipment = Equipment.MACHINE,
            instructions = "Controlled full range motion with pause at bottom to kill bounce and target the soleus."
        ),
        ExerciseEntity(
            name = "Hack Squat",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = "GLUTES",
            equipment = Equipment.MACHINE,
            instructions = "Keep lower back and head pinned against the pad. Lower under control to deep knee flexion and press straight through feet."
        ),

        // GLUTES
        ExerciseEntity(
            name = "Barbell Hip Thrust",
            primaryMuscle = MuscleGroup.GLUTES,
            secondaryMuscles = "LEGS,CORE",
            equipment = Equipment.BARBELL,
            instructions = "Upper back across bench, padded bar over hips. Drive through heels to full hip extension, tucking chin and squeezing glutes."
        ),
        ExerciseEntity(
            name = "Cable Glute Kickback",
            primaryMuscle = MuscleGroup.GLUTES,
            secondaryMuscles = "LEGS",
            equipment = Equipment.CABLE,
            instructions = "Brace core holding the frame. Extend strapped leg backward and slightly outward without hyperextending lower back."
        ),
        ExerciseEntity(
            name = "Hip Abduction Machine",
            primaryMuscle = MuscleGroup.GLUTES,
            secondaryMuscles = "",
            equipment = Equipment.MACHINE,
            instructions = "Press knees smoothly outward against pads, hold peak contraction briefly, and return slowly."
        ),

        // CORE
        ExerciseEntity(
            name = "Cable Crunch",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = "",
            equipment = Equipment.CABLE,
            instructions = "Kneel with rope beside ears. Round your spine downward pulling elbows toward knees—hips stay still."
        ),
        ExerciseEntity(
            name = "Hanging Leg Raise",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = "",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Avoid swinging. Curl pelvis upward toward your ribs rather than just kicking legs up."
        ),
        ExerciseEntity(
            name = "Ab Wheel Rollout",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = "SHOULDERS",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Brace abs and squeeze glutes with slight rounded upper back. Roll out only as far as lower back stays flat."
        ),
        ExerciseEntity(
            name = "Plank",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = "SHOULDERS",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Elbows under shoulders, glutes squeezed, pull elbows toward toes mentally. Log hold time in reps (seconds)."
        ),
        ExerciseEntity(
            name = "Russian Twist",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = "",
            equipment = Equipment.BODYWEIGHT,
            instructions = "Lean back slightly keeping chest up. Rotate torso side to side under control."
        )
    )

    fun starterRoutines(): List<RoutineTemplate> = listOf(
        RoutineTemplate(
            name = "Push Day (PPL)",
            notes = "Chest, shoulders, and triceps",
            dayOfWeek = 1,
            exercises = listOf(
                RoutineTemplateExercise("Barbell Bench Press", 4, "6-8", 150),
                RoutineTemplateExercise("Incline Dumbbell Press", 3, "8-12", 120),
                RoutineTemplateExercise("Seated Dumbbell Shoulder Press", 3, "8-10", 120),
                RoutineTemplateExercise("Dumbbell Lateral Raise", 4, "12-15", 60),
                RoutineTemplateExercise("Cable Chest Fly", 3, "12-15", 60),
                RoutineTemplateExercise("Cable Triceps Pushdown", 3, "10-12", 75)
            )
        ),
        RoutineTemplate(
            name = "Pull Day (PPL)",
            notes = "Back, rear delts, and biceps",
            dayOfWeek = 3,
            exercises = listOf(
                RoutineTemplateExercise("Lat Pulldown", 4, "8-12", 120),
                RoutineTemplateExercise("Barbell Bent-Over Row", 4, "6-10", 120),
                RoutineTemplateExercise("Seated Cable Row", 3, "10-12", 90),
                RoutineTemplateExercise("Face Pull", 3, "12-15", 60),
                RoutineTemplateExercise("Incline Dumbbell Curl", 3, "10-12", 75),
                RoutineTemplateExercise("Hammer Curl", 3, "10-12", 75)
            )
        ),
        RoutineTemplate(
            name = "Leg Day (PPL)",
            notes = "Quads, hamstrings, glutes, and calves",
            dayOfWeek = 5,
            exercises = listOf(
                RoutineTemplateExercise("Barbell Back Squat", 4, "6-8", 180),
                RoutineTemplateExercise("Romanian Deadlift (Barbell)", 3, "8-10", 150),
                RoutineTemplateExercise("Leg Press", 3, "10-12", 120),
                RoutineTemplateExercise("Seated Leg Curl", 3, "10-15", 90),
                RoutineTemplateExercise("Leg Extension", 3, "12-15", 75),
                RoutineTemplateExercise("Standing Calf Raise", 4, "12-15", 60)
            )
        ),
        RoutineTemplate(
            name = "Full Body 3-Day",
            notes = "Balanced compound session for 3 days/week",
            dayOfWeek = null,
            exercises = listOf(
                RoutineTemplateExercise("Barbell Back Squat", 3, "6-8", 150),
                RoutineTemplateExercise("Barbell Bench Press", 3, "6-8", 150),
                RoutineTemplateExercise("Seated Cable Row", 3, "10-12", 90),
                RoutineTemplateExercise("Overhead Barbell Press", 3, "8-10", 120),
                RoutineTemplateExercise("Romanian Deadlift (Dumbbell)", 3, "10-12", 120),
                RoutineTemplateExercise("Hanging Leg Raise", 3, "10-15", 60)
            )
        )
    )
}
