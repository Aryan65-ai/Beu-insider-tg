package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedFileEntity
import com.example.data.local.PurchasedNoteEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.AcademicDoc
import com.example.data.model.BranchDetail
import com.example.data.model.ContentType
import com.example.data.model.DocPage
import com.example.data.model.DownloadableFile
import com.example.data.model.NoticeItem
import com.example.data.model.StudentResult
import com.example.data.model.SubjectResult
import com.example.data.model.SyllabusItem
import com.example.data.model.SyllabusSubject
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BeuRepository(private val database: AppDatabase) {

    private val userDao = database.userDao()
    private val purchaseDao = database.purchaseDao()
    private val bookmarkDao = database.bookmarkDao()
    private val downloadDao = database.downloadDao()

    val userProfile: Flow<UserProfile> = userDao.getUserProfile().map { entity ->
        if (entity != null) {
            UserProfile(
                id = entity.id,
                name = entity.name,
                email = entity.email,
                branch = entity.branch,
                semester = entity.semester,
                college = entity.college,
                regNumber = entity.regNumber,
                isProfileSetup = entity.isProfileSetup,
                isGoogleSignedIn = entity.isGoogleSignedIn,
                isLoggedIn = entity.isLoggedIn
            )
        } else {
            UserProfile(
                id = "beu_student_1",
                name = "Rishan Raj",
                email = "rishan.raj@beu-bih.ac.in",
                branch = "CSE",
                semester = 4,
                college = "MIT Muzaffarpur",
                regNumber = "123456",
                isProfileSetup = true,
                isGoogleSignedIn = true,
                isLoggedIn = true
            )
        }
    }

    val purchasedNoteIds: Flow<Set<String>> = purchaseDao.getAllPurchases().map { list ->
        list.map { it.noteId }.toSet()
    }

    val bookmarkedDocIds: Flow<Set<String>> = bookmarkDao.getAllBookmarks().map { list ->
        list.map { it.docId }.toSet()
    }

    val downloadedFileIds: Flow<Set<String>> = downloadDao.getAllDownloads().map { list ->
        list.map { it.fileId }.toSet()
    }

    val downloadedFiles: Flow<List<DownloadedFileEntity>> = downloadDao.getAllDownloads()

    suspend fun saveUserProfile(profile: UserProfile) {
        userDao.insertOrUpdateProfile(
            UserProfileEntity(
                id = profile.id,
                name = profile.name,
                email = profile.email,
                branch = profile.branch,
                semester = profile.semester,
                college = profile.college,
                regNumber = profile.regNumber,
                isProfileSetup = profile.isProfileSetup,
                isGoogleSignedIn = profile.isGoogleSignedIn,
                isLoggedIn = profile.isLoggedIn
            )
        )
    }

    suspend fun completePurchase(noteId: String, title: String, amount: Int, paymentId: String, orderId: String) {
        purchaseDao.recordPurchase(
            PurchasedNoteEntity(
                noteId = noteId,
                noteTitle = title,
                amountInr = amount,
                purchaseDate = System.currentTimeMillis(),
                paymentId = paymentId,
                orderId = orderId
            )
        )
    }

    suspend fun toggleBookmark(doc: AcademicDoc, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            bookmarkDao.removeBookmark(doc.id)
        } else {
            bookmarkDao.addBookmark(
                BookmarkEntity(
                    docId = doc.id,
                    title = doc.title,
                    subject = doc.subject
                )
            )
        }
    }

    suspend fun recordDownload(file: DownloadableFile) {
        downloadDao.recordDownload(
            DownloadedFileEntity(
                fileId = file.id,
                fileName = file.fileName,
                title = file.title,
                fileSizeMb = file.fileSizeMb,
                category = file.category,
                linkedDocId = file.linkedDocId
            )
        )
    }

    suspend fun removeDownload(fileId: String) {
        downloadDao.removeDownload(fileId)
    }

    fun getAllAcademicDocs(): List<AcademicDoc> = sampleAcademicDocs
    fun getAllBranches(): List<BranchDetail> = sampleBranches
    fun getAllSyllabi(): List<SyllabusItem> = sampleSyllabi
    fun getAllDownloadableFiles(): List<DownloadableFile> = sampleDownloadableFiles
    fun getAllNotices(): List<NoticeItem> = sampleNotices

    fun getStudentResult(regNo: String, sem: Int): StudentResult {
        val cleanReg = regNo.trim().ifEmpty { "123456" }
        return generateMockResult(cleanReg, sem)
    }

    companion object {
        val collegesList = listOf(
            "MIT Muzaffarpur",
            "BCE Bhagalpur",
            "DCE Darbhanga",
            "GCE Gaya",
            "LNJPIT Chhapra",
            "BCE Patna (Bakhtiyarpur)",
            "KEC Katihar",
            "SIT Sitamarhi",
            "SCE Sasaram",
            "GEC Samastipur",
            "GEC Vaishali",
            "GEC Banka",
            "GEC Jamui",
            "GEC Madhepura",
            "GEC Purnea",
            "GEC Saharsa",
            "GEC Nawada",
            "GEC Buxar"
        )

        val branchCodes = listOf("CSE", "AIML", "ECE", "EE", "ME", "CE", "IT", "EEE")
    }
}

private val sampleBranches = listOf(
    BranchDetail(
        code = "CSE",
        name = "Computer Science & Engineering",
        shortTitle = "Computer Science",
        overview = "Core computing, algorithms, operating systems, DBMS, computer networks, and software engineering tailored for BEU's B.Tech curriculum.",
        coreSubjects = listOf("Data Structures & Algorithms", "Operating Systems", "DBMS", "Computer Networks", "Compiler Design", "Software Engineering"),
        careerPaths = listOf("Software Engineer", "Backend / Cloud Architect", "Data Engineer", "Systems Developer")
    ),
    BranchDetail(
        code = "AIML",
        name = "Artificial Intelligence & Machine Learning",
        shortTitle = "AI & ML",
        overview = "Specialized B.Tech track covering deep learning, statistical modeling, NLP, computer vision, and intelligent systems.",
        coreSubjects = listOf("Machine Learning", "Deep Neural Networks", "Natural Language Processing", "Python for AI", "Linear Algebra & Probability"),
        careerPaths = listOf("ML Engineer", "AI Research Scientist", "Data Scientist", "Computer Vision Engineer")
    ),
    BranchDetail(
        code = "ECE",
        name = "Electronics & Communication Engineering",
        shortTitle = "Electronics",
        overview = "Analog & digital electronics, VLSI design, microprocessors, embedded systems, and modern wireless communication.",
        coreSubjects = listOf("Analog Circuits", "Signals & Systems", "8085/8086 Microprocessors", "Digital Signal Processing", "VLSI Design"),
        careerPaths = listOf("VLSI Design Engineer", "Embedded Firmware Engineer", "RF & Telecom Specialist", "IoT Architect")
    ),
    BranchDetail(
        code = "EE",
        name = "Electrical Engineering",
        shortTitle = "Electrical",
        overview = "Power generation, high-voltage transmission, electrical machines, control systems, and power electronics.",
        coreSubjects = listOf("Electrical Machines", "Power Systems", "Control Systems", "Power Electronics", "Network Theory"),
        careerPaths = listOf("Power Grid Engineer", "PSU Technical Officer", "Control Automation Lead", "EV Powertrain Engineer")
    ),
    BranchDetail(
        code = "EEE",
        name = "Electrical & Electronics Engineering",
        shortTitle = "Electrical & Electronics",
        overview = "Dual focus combining heavy power engineering with embedded microcontrollers, instrumentation, and smart grid automation.",
        coreSubjects = listOf("Power Electronics", "Microcontrollers", "Electrical Measurements", "Control Engineering", "Digital Logic"),
        careerPaths = listOf("Smart Grid Engineer", "Instrumentation Specialist", "Hardware Validation Engineer", "Industrial Automation")
    ),
    BranchDetail(
        code = "ME",
        name = "Mechanical Engineering",
        shortTitle = "Mechanical",
        overview = "Thermodynamics, fluid mechanics, heat transfer, strength of materials, CAD/CAM, and robotics manufacturing.",
        coreSubjects = listOf("Thermodynamics", "Heat & Mass Transfer", "Fluid Mechanics", "Theory of Machines", "Machine Design"),
        careerPaths = listOf("Design & CAD Engineer", "Thermal Systems Engineer", "Manufacturing Lead", "Automotive R&D")
    ),
    BranchDetail(
        code = "CE",
        name = "Civil Engineering",
        shortTitle = "Civil",
        overview = "Structural design (IS 456), geotechnical soil mechanics, transportation highways, hydrology, and environmental engineering.",
        coreSubjects = listOf("Design of Concrete Structures", "Geotechnical Engineering", "Structural Analysis", "Transportation Engg", "Fluid Mechanics"),
        careerPaths = listOf("Structural Design Engineer", "Site Project Manager", "Highway & Infrastructure Lead", "Geotechnical Consultant")
    ),
    BranchDetail(
        code = "IT",
        name = "Information Technology",
        shortTitle = "Information Tech",
        overview = "Enterprise software systems, web/mobile engineering, cybersecurity, cloud computing, and distributed databases.",
        coreSubjects = listOf("Web Technologies", "Information Security", "Distributed Systems", "DBMS", "Cloud Computing"),
        careerPaths = listOf("Full-Stack Developer", "Cybersecurity Analyst", "DevOps Engineer", "Product Engineer")
    )
)

private val sampleSyllabi = listOf(
    SyllabusItem(
        id = "syl_cse",
        branchCode = "CSE",
        title = "CSE Syllabus",
        semester = 4,
        fileName = "BEU_CSE_Syllabus.pdf",
        fileSizeMb = 1.2,
        subjects = listOf(
            SyllabusSubject("100401", "Discrete Mathematics", 4, "Sets, Relations, Posets, Lattices, Graph Theory, Algebraic Structures"),
            SyllabusSubject("100402", "Computer Organization & Architecture", 4, "Pipelining, Memory Hierarchy, Cache Mapping, ALU Design, I/O Organization"),
            SyllabusSubject("100403", "Design & Analysis of Algorithms", 4, "Asymptotic Analysis, Divide & Conquer, Dynamic Programming, Greedy, NP-Completeness"),
            SyllabusSubject("100404", "Operating Systems", 4, "Process Scheduling, Deadlocks, Semaphores, Paging, Virtual Memory, File Systems"),
            SyllabusSubject("100405", "Database Management Systems", 4, "ER Diagrams, SQL, Normalization (1NF-BCNF), Transactions, Concurrency Control")
        )
    ),
    SyllabusItem(
        id = "syl_aiml",
        branchCode = "AIML",
        title = "AIML Syllabus",
        semester = 4,
        fileName = "BEU_AIML_Syllabus.pdf",
        fileSizeMb = 1.1,
        subjects = listOf(
            SyllabusSubject("105401", "Statistical Foundations for AI", 4, "Probability Distributions, Hypothesis Testing, Bayesian Inference, Regression"),
            SyllabusSubject("105402", "Artificial Intelligence", 4, "Heuristic Search, A*, Constraint Satisfaction, First-Order Logic, Planning"),
            SyllabusSubject("105403", "Machine Learning", 4, "Supervised/Unsupervised Learning, SVM, Decision Trees, Ensemble Methods"),
            SyllabusSubject("105404", "Python & Data Science Lab", 3, "NumPy, Pandas, Scikit-Learn, Feature Engineering & Visualization")
        )
    ),
    SyllabusItem(
        id = "syl_ece",
        branchCode = "ECE",
        title = "ECE Syllabus",
        semester = 4,
        fileName = "BEU_ECE_Syllabus.pdf",
        fileSizeMb = 1.3,
        subjects = listOf(
            SyllabusSubject("104401", "Analog & Digital Communication", 4, "AM, FM, PCM, Delta Modulation, QPSK, Information Theory & Coding"),
            SyllabusSubject("104402", "Microprocessors & Microcontrollers", 4, "8085/8086 Architecture, Assembly Programming, 8255 PPI, 8051 Interfacing"),
            SyllabusSubject("104403", "Signals & Systems", 4, "Fourier Transform, Laplace Transform, Z-Transform, LTI Systems"),
            SyllabusSubject("104404", "Analog Circuits", 4, "Op-Amp Applications, Feedback Amplifiers, Oscillators, Active Filters")
        )
    ),
    SyllabusItem(
        id = "syl_ee",
        branchCode = "EE",
        title = "EE Syllabus",
        semester = 4,
        fileName = "BEU_EE_Syllabus.pdf",
        fileSizeMb = 1.2,
        subjects = listOf(
            SyllabusSubject("103401", "Electrical Machines II", 4, "Synchronous Generators, Induction Motors, Torque-Slip Characteristics"),
            SyllabusSubject("103402", "Power Systems I", 4, "Transmission Line Parameters, Corona, Underground Cables, Sag & Tension"),
            SyllabusSubject("103403", "Control Systems", 4, "Root Locus, Bode Plots, Nyquist Stability Criterion, State Space Analysis"),
            SyllabusSubject("103404", "Digital Electronics", 3, "Combinational & Sequential Circuits, Counters, Shift Registers, ADC/DAC")
        )
    ),
    SyllabusItem(
        id = "syl_me",
        branchCode = "ME",
        title = "ME Syllabus",
        semester = 4,
        fileName = "BEU_ME_Syllabus.pdf",
        fileSizeMb = 1.4,
        subjects = listOf(
            SyllabusSubject("102401", "Applied Thermodynamics", 4, "Rankine Cycle, Steam Turbines, Nozzles, Gas Turbines & Jet Propulsion"),
            SyllabusSubject("102402", "Fluid Mechanics & Hydraulic Machines", 4, "Navier-Stokes, Boundary Layer, Pelton/Francis Turbines, Centrifugal Pumps"),
            SyllabusSubject("102403", "Strength of Materials", 4, "Bending Moment & Shear Force, Torsion, Principal Stresses, Columns"),
            SyllabusSubject("102404", "Manufacturing Processes", 4, "Metal Casting, Welding, Forming, Machining & CNC Fundamentals")
        )
    ),
    SyllabusItem(
        id = "syl_ce",
        branchCode = "CE",
        title = "CE Syllabus",
        semester = 4,
        fileName = "BEU_CE_Syllabus.pdf",
        fileSizeMb = 1.3,
        subjects = listOf(
            SyllabusSubject("101401", "Structural Analysis", 4, "Indeterminate Beams, Slope Deflection, Moment Distribution, Arches"),
            SyllabusSubject("101402", "Design of Concrete Structures", 4, "IS 456:2000 Limit State Design, Beams, Slabs, Columns & Footings"),
            SyllabusSubject("101403", "Geotechnical Engineering", 4, "Soil Index Properties, Permeability, Terzaghi Consolidation, Shear Strength"),
            SyllabusSubject("101404", "Hydraulics & Open Channel Flow", 4, "Uniform Flow, Gradually Varied Flow, Hydraulic Jump, Spillways")
        )
    ),
    SyllabusItem(
        id = "syl_it",
        branchCode = "IT",
        title = "IT Syllabus",
        semester = 4,
        fileName = "BEU_IT_Syllabus.pdf",
        fileSizeMb = 1.1,
        subjects = listOf(
            SyllabusSubject("106401", "Web Engineering & React", 4, "HTML5/CSS3, Modern JS, REST APIs, Node/Express, Frontend Frameworks"),
            SyllabusSubject("106402", "Computer Networks", 4, "OSI & TCP/IP, Subnetting, Routing Protocols, HTTP/DNS/TLS"),
            SyllabusSubject("106403", "Database Management Systems", 4, "SQL, Relational Algebra, Transactions, Indexing & B+ Trees")
        )
    ),
    SyllabusItem(
        id = "syl_eee",
        branchCode = "EEE",
        title = "EEE Syllabus",
        semester = 4,
        fileName = "BEU_EEE_Syllabus.pdf",
        fileSizeMb = 1.2,
        subjects = listOf(
            SyllabusSubject("110401", "Power Electronics", 4, "SCR, MOSFET, IGBT, Controlled Rectifiers, Inverters & Choppers"),
            SyllabusSubject("110402", "Microcontrollers & PLC", 4, "8051 Programming, ARM Cortex-M Basics, Industrial Ladder Logic"),
            SyllabusSubject("110403", "Electrical Measurements", 3, "Bridges, Wattmeters, CT/PT, Digital Oscilloscopes & Transducers")
        )
    )
)

private val sampleDownloadableFiles = listOf(
    DownloadableFile(
        id = "dl_beu_syllabus",
        fileName = "BEU Syllabus.pdf",
        title = "BEU B.Tech Official Master Syllabus 2026",
        fileSizeMb = 1.2,
        category = "Syllabus",
        linkedDocId = "free_cse4_daa_notes"
    ),
    DownloadableFile(
        id = "dl_cse_notes",
        fileName = "CSE Notes.pdf",
        title = "CSE 4th Sem Complete Study Notes",
        fileSizeMb = 2.5,
        category = "Notes",
        linkedDocId = "free_cse4_daa_notes"
    ),
    DownloadableFile(
        id = "dl_pyq_2023",
        fileName = "PYQ 2023.pdf",
        title = "BEU Official 2023 Question Bank",
        fileSizeMb = 1.8,
        category = "PYQ",
        linkedDocId = "pyq_cse4_daa_2023"
    ),
    DownloadableFile(
        id = "dl_branch_info",
        fileName = "Branch Info.pdf",
        title = "BEU Engineering Branches & Credit Handbook",
        fileSizeMb = 1.0,
        category = "Info",
        linkedDocId = "free_cse5_os_complete"
    ),
    DownloadableFile(
        id = "dl_ece_pyq_2024",
        fileName = "ECE PYQ 2024.pdf",
        title = "ECE Microprocessors Official Paper 2024",
        fileSizeMb = 1.6,
        category = "PYQ",
        linkedDocId = "pyq_ece5_micro_2024"
    )
)

private val sampleAcademicDocs = listOf(
    AcademicDoc(
        id = "free_cse4_daa_notes",
        title = "CSE 4th Sem Notes: Design & Analysis of Algorithms",
        subject = "Design & Analysis of Algorithms",
        branch = "CSE",
        semester = 4,
        year = "2025",
        type = ContentType.FREE_NOTE,
        author = "Prof. A. K. Jha (MIT Muzaffarpur)",
        totalPages = 44,
        fileSizeMb = 2.5,
        priceInr = 0,
        rating = 4.9,
        downloads = 5420,
        description = "Complete BEU 4th Semester DAA notes covering Recurrence Relations, Master Theorem, Merge/Quick Sort, Greedy Knapsack, Matrix Chain Multiplication, 0/1 Knapsack DP, and Backtracking.",
        tags = listOf("CSE 4th Sem Notes", "Free", "Algorithms", "Solved Examples"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Unit 1: Asymptotic Complexity & Master Theorem",
                previewHeading = "1.1 Time Complexity & Recurrence Solvers",
                bodyText = "For T(n) = aT(n/b) + f(n) where a >= 1 and b > 1:\n• Case 1: If f(n) = O(n^(log_b(a) - e)), then T(n) = Theta(n^(log_b(a))).\n• Case 2: If f(n) = Theta(n^(log_b(a)) * log^k(n)), then T(n) = Theta(n^(log_b(a)) * log^(k+1)(n)).\n• Case 3: If f(n) = Omega(n^(log_b(a) + e)) and a*f(n/b) <= c*f(n), then T(n) = Theta(f(n)).",
                keyFormulasOrPoints = listOf(
                    "Binary Search: T(n) = T(n/2) + O(1) -> O(log n)",
                    "Merge Sort: T(n) = 2T(n/2) + O(n) -> O(n log n)",
                    "Strassen's Matrix Multiplication: 7 recursive calls -> O(n^2.81)"
                )
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Unit 2: Dynamic Programming Essentials",
                previewHeading = "2.1 0/1 Knapsack & Longest Common Subsequence",
                bodyText = "Dynamic Programming breaks overlapping subproblems and stores intermediate results in a memoization table.\n\n0/1 Knapsack Recurrence:\nV[i, w] = max(V[i-1, w], val[i] + V[i-1, w - wt[i]]) if wt[i] <= w.\nTime Complexity: O(n * W) pseudo-polynomial.",
                keyFormulasOrPoints = listOf(
                    "Optimal Substructure vs Overlapping Subproblems",
                    "Matrix Chain Multiplication parenthesization table",
                    "Floyd-Warshall All-Pairs Shortest Path O(V^3)"
                )
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Unit 1: Asymptotic Complexity & Master Theorem",
                previewHeading = "1.1 Time Complexity & Recurrence Solvers",
                bodyText = "Master Theorem 3 cases with worked BEU university exam proofs and recursion tree diagrams.",
                keyFormulasOrPoints = listOf("Binary Search O(log n)", "Merge Sort O(n log n)", "Strassen's O(n^2.81)")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Unit 2: Dynamic Programming Essentials",
                previewHeading = "2.1 0/1 Knapsack & LCS",
                bodyText = "Bottom-up tabulation for 0/1 Knapsack, Matrix Chain Multiplication, and LCS.",
                keyFormulasOrPoints = listOf("DP Table Construction", "MCM O(n^3)", "Floyd-Warshall")
            ),
            DocPage(
                pageNumber = 3,
                pageTitle = "Unit 3: Greedy Algorithms & Graph Traversals",
                previewHeading = "3.1 Dijkstra, Prim's & Kruskal's MST",
                bodyText = "Greedy choice property guarantees global optimum for Fractional Knapsack, Huffman Coding, Kruskal's MST (with Union-Find), and Dijkstra's Shortest Path (non-negative weights).",
                keyFormulasOrPoints = listOf("Huffman Tree variable-length prefix codes", "Kruskal O(E log E)", "Dijkstra O((V+E) log V)")
            )
        )
    ),

    AcademicDoc(
        id = "prem_cse4_dbms_master",
        title = "DBMS Master Handwritten Notes (Normalization, Transactions & SQL)",
        subject = "Database Management Systems",
        branch = "CSE",
        semester = 4,
        year = "2025",
        type = ContentType.PREMIUM_NOTE,
        author = "Toppers Academy (MIT Muzaffarpur)",
        totalPages = 48,
        fileSizeMb = 4.2,
        priceInr = 49,
        rating = 4.9,
        downloads = 3840,
        description = "Complete high-yield handwritten notes tailored for BEU examinations. Covers ER-modeling, Relational Algebra, BCNF/3NF step-by-step algorithms, ACID properties, Conflict Serializability proofs, and 50+ solved numericals.",
        tags = listOf("Premium", "CSE 4th Sem Notes", "Handwritten", "Solved Numericals"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Module 1: ER-Modeling & Relational Schema Mapping",
                previewHeading = "1.1 Entity-Relationship Conceptual Design",
                bodyText = "In Bihar Engineering University (BEU) exams, Module 1 repeatedly tests Strong vs Weak Entities, Specialization/Generalization, and conversion of ER to Relational Tables.\n\n• Key Rule for 1:N Mapping: Place the primary key of the '1' side entity into the table of the 'N' side entity as a Foreign Key.\n• Weak Entity Representation: Double rectangle for weak entity, double diamond for identifying relationship.",
                keyFormulasOrPoints = listOf(
                    "ER to Relational Table Conversion Rules (BEU 7-marker)",
                    "Composite & Multi-valued attribute decomposition",
                    "Total vs Partial Participation Constraints"
                )
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Module 2: Functional Dependencies & Normalization",
                previewHeading = "2.1 Step-by-Step BCNF vs 3NF Decomposition",
                bodyText = "A relation R is in 3NF if for every non-trivial FD X -> Y, either X is a Super Key OR Y is a Prime Attribute.\nA relation is in BCNF if for every non-trivial FD X -> Y, X is strictly a Super Key.\n\nNote: Every BCNF decomposition is Lossless, whereas 3NF guarantees BOTH Lossless Join and Dependency Preservation.",
                keyFormulasOrPoints = listOf(
                    "Candidate Key discovery using Attribute Closure (X+)",
                    "Canonical / Minimal Cover algorithm",
                    "Lossless Join verification via Chase Tableau"
                )
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Module 1: ER-Modeling & Relational Schema Mapping",
                previewHeading = "1.1 Entity-Relationship Conceptual Design",
                bodyText = "Complete ER diagram notation, 1:N & M:N mapping rules, and weak entity schemas.",
                keyFormulasOrPoints = listOf("ER Mapping", "Weak Entities", "Participation Constraints")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Module 2: Functional Dependencies & Normalization",
                previewHeading = "2.1 BCNF vs 3NF",
                bodyText = "Step-by-step decomposition examples with lossless join & dependency preservation checks.",
                keyFormulasOrPoints = listOf("Closure X+", "BCNF Proof", "3NF Synthesis")
            ),
            DocPage(
                pageNumber = 3,
                pageTitle = "Module 3: Transactions & Concurrency Control",
                previewHeading = "3.1 Precedence Graph & Conflict Serializability",
                bodyText = "Draw directed edge Ti -> Tj for conflicting R-W, W-R, W-W pairs on the same item. Acyclic graph proves Conflict Serializability!",
                keyFormulasOrPoints = listOf("ACID Properties", "Precedence Graph", "Strict 2PL & Deadlock Prevention")
            )
        )
    ),

    AcademicDoc(
        id = "pyq_cse4_daa_2023",
        title = "BEU CSE 4th Sem Official PYQ Bundle (2023-2025)",
        subject = "CSE Core Subjects",
        branch = "CSE",
        semester = 4,
        year = "2023",
        type = ContentType.PYQ,
        author = "BEU Examination Board",
        totalPages = 14,
        fileSizeMb = 1.8,
        priceInr = 0,
        rating = 4.9,
        downloads = 6190,
        description = "Official BEU 4th Semester question papers with Group A objective keys and Group B/C solution hints for DAA, COA, Discrete Math, and OS.",
        tags = listOf("PYQ", "CSE 4th Sem", "2023 Paper", "Official"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "BEU 4th Sem Exam 2023 - Group A (14 Marks)",
                previewHeading = "Compulsory Conceptual & MCQ Section",
                bodyText = "Q1 (a) Worst-case time complexity of Quick Sort is:\nAnswer: O(n^2) when array is already sorted and pivot is first/last element.\n\nQ1 (b) Which cache mapping technique has zero conflict misses?\nAnswer: Fully Associative Mapping.\n\nQ1 (c) Number of edges in a simple complete graph K_n:\nAnswer: n(n - 1) / 2.",
                keyFormulasOrPoints = listOf("Quick Sort Pivot Analysis", "Cache Mapping Formulas", "Graph Theory Identities")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Group B & C - Long Analytical Questions",
                previewHeading = "14-Mark University Problems",
                bodyText = "Q2. Solve the recurrence T(n) = 2T(n/2) + n log n using Recursion Tree and verify.\nQ3. Explain Booth's Multiplication Algorithm for signed 2's complement numbers (-7 * 3).\nQ4. Apply Banker's Algorithm to check if the system is in a safe state.",
                keyFormulasOrPoints = listOf("Booth's Algorithm", "Recursion Tree", "Banker's Safety Sequence")
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "BEU 4th Sem Exam 2023 - Group A",
                previewHeading = "Objective Questions & Rationales",
                bodyText = "All compulsory 2-mark objective solutions.",
                keyFormulasOrPoints = listOf("Quick Sort", "Cache Mapping", "Complete Graph")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Group B & C - Long Analytical Questions",
                previewHeading = "Detailed Subjective Marking Key",
                bodyText = "Booth's multiplication, Banker's algorithm, and recurrence solutions.",
                keyFormulasOrPoints = listOf("Booth's Steps", "Safe Sequence", "Master Method")
            )
        )
    ),

    AcademicDoc(
        id = "pyq_cse2_pps_2024",
        title = "BEU 2nd Sem PYQ: Programming for Problem Solving & Physics",
        subject = "Programming for Problem Solving",
        branch = "CSE",
        semester = 2,
        year = "2024",
        type = ContentType.PYQ,
        author = "BEU Examination Board",
        totalPages = 10,
        fileSizeMb = 1.5,
        priceInr = 0,
        rating = 4.8,
        downloads = 4720,
        description = "Official BEU 2nd Semester PYQ covering C pointers, recursion, structures, file handling, and engineering physics derivations.",
        tags = listOf("BEU 2nd Sem PYQ", "1st Year", "C Programming"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "BEU 2nd Sem Exam - Programming in C",
                previewHeading = "Pointers, Structures & File I/O",
                bodyText = "Q1. Differentiate between Call by Value and Call by Reference with swap() example.\nQ2. Write a C program using recursion to generate Fibonacci series up to N terms.\nQ3. Explain dynamic memory allocation functions: malloc(), calloc(), realloc(), and free().",
                keyFormulasOrPoints = listOf("Pointer Arithmetic", "Dynamic Memory Allocation", "Recursion Stack")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Group C - Sorting & File Handling",
                previewHeading = "Bubble Sort & File Operations",
                bodyText = "Q4. Write a C function to sort N integers using Bubble Sort and trace for [45, 12, 89, 23].\nQ5. Explain fopen() modes (r, w, a, r+) with student record file example.",
                keyFormulasOrPoints = listOf("Bubble Sort Trace", "FILE* Operations", "Struct vs Union")
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "BEU 2nd Sem Exam - Programming in C",
                previewHeading = "Pointers & Recursion",
                bodyText = "Call by value/reference, Fibonacci recursion, malloc vs calloc.",
                keyFormulasOrPoints = listOf("Pointers", "malloc/calloc", "Recursion")
            )
        )
    ),

    AcademicDoc(
        id = "free_aiml_notes",
        title = "AIML Notes: Machine Learning & Python Foundations",
        subject = "Machine Learning",
        branch = "AIML",
        semester = 4,
        year = "2025",
        type = ContentType.FREE_NOTE,
        author = "AI Club (BCE Bhagalpur)",
        totalPages = 38,
        fileSizeMb = 3.1,
        priceInr = 0,
        rating = 4.8,
        downloads = 2640,
        description = "Crisp study notes for AIML branch covering Linear & Logistic Regression, Gradient Descent, Decision Trees (Entropy & Gini), SVM Kernels, and K-Means Clustering.",
        tags = listOf("AIML Notes", "Free", "Machine Learning"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Module 1: Linear Regression & Gradient Descent",
                previewHeading = "Cost Function & Optimization",
                bodyText = "Hypothesis: h(x) = theta_0 + theta_1 * x\nMean Squared Error Cost J(theta) = (1 / 2m) * sum((h(x_i) - y_i)^2)\nGradient Descent Update: theta_j := theta_j - alpha * (dJ / d(theta_j)).",
                keyFormulasOrPoints = listOf("Bias-Variance Tradeoff", "L1 Lasso vs L2 Ridge Regularization", "Learning Rate Tuning")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Module 2: Decision Trees & Random Forests",
                previewHeading = "Information Gain & Gini Impurity",
                bodyText = "Entropy H(S) = -sum(p_i * log2(p_i))\nInformation Gain IG(S, A) = H(S) - sum((|S_v| / |S|) * H(S_v)).\nRandom Forest uses Bagging (Bootstrap Aggregating) with feature randomness to reduce variance.",
                keyFormulasOrPoints = listOf("ID3 vs CART Algorithm", "Pruning to prevent overfitting", "Confusion Matrix F1-Score")
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Module 1: Linear Regression & Gradient Descent",
                previewHeading = "Cost Function & Optimization",
                bodyText = "MSE, Gradient Descent, Regularization.",
                keyFormulasOrPoints = listOf("Bias-Variance", "L1/L2", "Gradient Descent")
            )
        )
    ),

    AcademicDoc(
        id = "free_cse5_os_complete",
        title = "Operating Systems Complete Course & Formula Guide",
        subject = "Operating Systems",
        branch = "CSE",
        semester = 5,
        year = "2025",
        type = ContentType.FREE_NOTE,
        author = "Prof. R. K. Singh (BCE Bhagalpur)",
        totalPages = 64,
        fileSizeMb = 3.5,
        priceInr = 0,
        rating = 4.7,
        downloads = 4120,
        description = "Standard syllabus notes covering Process Management, CPU Scheduling, Semaphores, Banker's Algorithm, Virtual Memory Paging, and Disk Scheduling.",
        tags = listOf("Free", "Operating Systems", "Sem 5"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Unit 1: Process Synchronization",
                previewHeading = "Critical Section Problem",
                bodyText = "3 requirements: Mutual Exclusion, Progress, Bounded Waiting. Peterson's solution satisfies all 3 for two concurrent processes.",
                keyFormulasOrPoints = listOf("Peterson's Solution", "Semaphores", "Producer-Consumer Problem")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Unit 2: Deadlocks & Banker's Algorithm",
                previewHeading = "Need Matrix & Safety Check",
                bodyText = "Need[i][j] = Max[i][j] - Allocation[i][j]. System is safe if there exists a safe sequence satisfying all processes.",
                keyFormulasOrPoints = listOf("4 Coffman Conditions", "Resource Allocation Graph", "Solved 14-mark numerical")
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Unit 1: Process Synchronization",
                previewHeading = "Critical Section",
                bodyText = "Mutual exclusion, progress, bounded waiting.",
                keyFormulasOrPoints = listOf("Peterson's", "Semaphores")
            )
        )
    ),

    AcademicDoc(
        id = "pyq_ece5_micro_2024",
        title = "BEU ECE Microprocessors 8085/8086 PYQ 2024",
        subject = "Microprocessors & Microcontrollers",
        branch = "ECE",
        semester = 5,
        year = "2024",
        type = ContentType.PYQ,
        author = "ECE Guild (LNJPIT Chhapra)",
        totalPages = 12,
        fileSizeMb = 1.6,
        priceInr = 0,
        rating = 4.9,
        downloads = 2310,
        description = "Official BEU ECE paper covering 8085 pinout, timing diagrams, 8086 segmented memory physical address calculation, and 8255 PPI interfacing.",
        tags = listOf("ECE", "PYQ", "8085/8086"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "8085 Hardware Interrupts & Timing",
                previewHeading = "Priority & Vector Addresses",
                bodyText = "TRAP (0024H, Non-maskable) > RST 7.5 (003CH) > RST 6.5 (0034H) > RST 5.5 (002CH) > INTR.\nPhysical Address in 8086 = Segment * 10H + Offset.",
                keyFormulasOrPoints = listOf("ALE Demultiplexing", "BIU vs EU", "8255 Control Word")
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "8085 Hardware Interrupts & Timing",
                previewHeading = "Priority & Vector Addresses",
                bodyText = "Complete 8085/8086 exam solutions.",
                keyFormulasOrPoints = listOf("TRAP/RST", "8086 Segmentation")
            )
        )
    ),

    AcademicDoc(
        id = "course_beu_sem_bootcamp",
        title = "Complete BEU Semester Mastery Course (DSA + DBMS + OS)",
        subject = "Core CS Placements & Exams",
        branch = "CSE",
        semester = 4,
        year = "2026",
        type = ContentType.COURSE,
        author = "BEU Insider Mentors",
        totalPages = 85,
        fileSizeMb = 6.4,
        priceInr = 99,
        rating = 4.9,
        downloads = 1980,
        description = "Structured module-by-module exam & placement prep course covering complete DSA, DBMS, and OS with video summaries, cheatsheets, and past 5-year solved university questions.",
        tags = listOf("Courses", "Bootcamp", "Sem 4 & 5", "Premium"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Course Roadmap: 14-Day BEU Exam Sprint",
                previewHeading = "High-Weightage Topic Breakdown",
                bodyText = "Module 1 (Days 1-4): DAA & Discrete Math core theorems.\nModule 2 (Days 5-8): DBMS Normalization, B+ Trees & ACID.\nModule 3 (Days 9-12): OS Synchronization, Deadlocks & Paging.\nModule 4 (Days 13-14): Full Mock Paper Solutions.",
                keyFormulasOrPoints = listOf("80/20 Exam Weightage Analysis", "Direct 7-mark & 14-mark Templates", "Code + Diagram Cheatsheets")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Lesson 1: Writing 14/14 Scoring Answers in BEU",
                previewHeading = "Examiner Rubric & Diagram Strategy",
                bodyText = "1. Always start with clean labeled block diagrams or state transitions.\n2. Highlight final complexity / numeric results in a neat box.\n3. Step-by-step dry run tables earn full partial credit even on tricky problems.",
                keyFormulasOrPoints = listOf("Block Diagram First Rule", "Stepwise Dry-Run Tables", "Time Allocation per Group")
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Course Roadmap: 14-Day BEU Exam Sprint",
                previewHeading = "High-Weightage Topic Breakdown",
                bodyText = "Complete 14-day study plan and topic checklists.",
                keyFormulasOrPoints = listOf("Weightage Map", "Templates")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Lesson 1: Answer Writing Strategy",
                previewHeading = "Examiner Rubric",
                bodyText = "Diagram-first strategy and dry-run tracing.",
                keyFormulasOrPoints = listOf("Diagrams", "Boxed Answers")
            ),
            DocPage(
                pageNumber = 3,
                pageTitle = "Lesson 2: Top 25 Repeated BEU Questions Solved",
                previewHeading = "Guaranteed High-Yield Solutions",
                bodyText = "Full worked solutions for the 25 highest frequency BEU questions across 2020-2025.",
                keyFormulasOrPoints = listOf("Banker's Algorithm", "BCNF Decomposition", "Master Theorem")
            )
        )
    ),

    AcademicDoc(
        id = "prem_civil_dcs",
        title = "Design of Concrete Structures (IS 456:2000) Topper Pack",
        subject = "Design of Concrete Structures",
        branch = "CE",
        semester = 5,
        year = "2025",
        type = ContentType.PREMIUM_NOTE,
        author = "Civil Gurukul (DCE Darbhanga)",
        totalPages = 52,
        fileSizeMb = 4.8,
        priceInr = 59,
        rating = 4.9,
        downloads = 1890,
        description = "Limit State Method design charts, singly & doubly reinforced beams, shear stirrups, and column design with 25+ solved BEU exam problems.",
        tags = listOf("Civil", "Premium", "IS 456"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Limit State of Collapse (Flexure)",
                previewHeading = "IS 456 Cl. 38.1 Stress Block",
                bodyText = "Maximum strain in concrete at outer compression fiber = 0.0035.\nDesign stress = 0.446 fck.\nXu = (0.87 * fy * Ast) / (0.36 * fck * b).",
                keyFormulasOrPoints = listOf("Xu,max / d ratios", "Balanced vs Under-reinforced", "Moment of Resistance")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "Shear, Torsion & Development Length",
                previewHeading = "Ld & Anchorage Bond",
                bodyText = "Ld = (phi * sigma_s) / (4 * tau_bd). Increase tau_bd by 60% for HYSD Fe415/Fe500 bars and 25% in compression.",
                keyFormulasOrPoints = listOf("Development Length", "Stirrup Spacing Limits", "Torsion Equivalent Shear")
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Limit State of Collapse",
                previewHeading = "Stress Block Parameters",
                bodyText = "IS 456 flexure equations and solved beam problems.",
                keyFormulasOrPoints = listOf("Stress Block", "Moment of Resistance")
            )
        )
    ),

    AcademicDoc(
        id = "free_mech_thermo",
        title = "Mechanical Engineering: Thermodynamics & Heat Transfer Notes",
        subject = "Heat Transfer",
        branch = "ME",
        semester = 4,
        year = "2025",
        type = ContentType.FREE_NOTE,
        author = "Prof. S. N. Verma (GCE Gaya)",
        totalPages = 42,
        fileSizeMb = 2.9,
        priceInr = 0,
        rating = 4.8,
        downloads = 2950,
        description = "Covers Laws of Thermodynamics, Rankine & Brayton cycles, Fourier's Law, Critical Radius of Insulation, and LMTD/NTU Heat Exchangers.",
        tags = listOf("Mechanical", "Free", "Formula Sheet"),
        previewPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Critical Radius of Insulation",
                previewHeading = "Cylinders & Spheres",
                bodyText = "For Cylinder: rc = k / h.\nFor Sphere: rc = 2k / h.\nAdding insulation below rc increases heat loss until r reaches rc.",
                keyFormulasOrPoints = listOf("rc = k/h", "Fin Efficiency", "Thermal Resistance")
            ),
            DocPage(
                pageNumber = 2,
                pageTitle = "LMTD & NTU Heat Exchangers",
                previewHeading = "Counter-Flow vs Parallel-Flow",
                bodyText = "Delta_T_m = (Delta_T1 - Delta_T2) / ln(Delta_T1 / Delta_T2). Counter-flow yields higher LMTD for same terminal temperatures.",
                keyFormulasOrPoints = listOf("LMTD Equation", "Effectiveness-NTU", "Stefan-Boltzmann Law")
            )
        ),
        fullPages = listOf(
            DocPage(
                pageNumber = 1,
                pageTitle = "Critical Radius of Insulation",
                previewHeading = "Cylinders & Spheres",
                bodyText = "Derivations and thermal resistance networks.",
                keyFormulasOrPoints = listOf("rc = k/h", "LMTD")
            )
        )
    )
)

private val sampleNotices = listOf(
    NoticeItem(
        id = "not_beu_2026_exam_form",
        title = "BEU Exam Form 2026 Coming Soon...",
        category = "Exam",
        date = "Today • NEW",
        refNumber = "BEU/Exam/2026/148",
        summary = "Bihar Engineering University (BEU), Patna will soon open the online examination form submission window for B.Tech 2nd, 4th, 6th, and 8th Semester regular & backlog examinations 2026. Students are advised to verify their registration number, ABC ID, and internal attendance records through their respective college nodal portals.",
        isUrgent = true,
        pdfAttachment = "BEU_Exam_Form_2026_Advisory.pdf"
    ),
    NoticeItem(
        id = "not_beu_2026_02",
        title = "Examination Schedule for B.Tech Even & Odd Semesters 2026",
        category = "Exam",
        date = "18 Nov 2026",
        refNumber = "BEU/Exam/2026/132",
        summary = "Comprehensive date-sheet for theory examinations across all affiliated government and private engineering colleges in Bihar. Morning shift: 10:00 AM - 01:00 PM; Afternoon shift: 02:00 PM - 05:00 PM.",
        isUrgent = false,
        pdfAttachment = "BEU_Theory_Exam_Routine_2026.pdf"
    ),
    NoticeItem(
        id = "not_beu_2026_03",
        title = "Declaration of B.Tech 4th Semester (Regular & Backlog) Results",
        category = "Result",
        date = "10 Nov 2026",
        refNumber = "BEU/Result/2026/211",
        summary = "Results for B.Tech 4th Semester have been published on the official web portal (results.beu-bih.ac.in). Students can check their SGPA/CGPA in the Results Portal inside BEU Insider.",
        isUrgent = true,
        pdfAttachment = "Result_Notification_Sem4_BEU.pdf"
    ),
    NoticeItem(
        id = "not_beu_2026_04",
        title = "Revised Syllabus & AI/ML Electives Framework (2026 Scheme)",
        category = "Circular",
        date = "02 Nov 2026",
        refNumber = "BEU/Curriculum/2026/044",
        summary = "The Academic Council has approved updated syllabus structures for CSE, AIML, ECE, EE, EEE, ME, CE, and IT branches with hands-on project credits.",
        isUrgent = false,
        pdfAttachment = "BEU_Revised_Syllabus_2026.pdf"
    )
)

private fun generateMockResult(regNo: String, sem: Int): StudentResult {
    val hash = (regNo.hashCode() and 0x7FFFFFFF) % 100
    val college = if (hash % 2 == 0) "Muzaffarpur Institute of Technology (MIT)" else "Bhagalpur College of Engineering (BCE)"
    val branch = when (hash % 4) {
        0 -> "Computer Science & Engineering"
        1 -> "Civil Engineering"
        2 -> "Mechanical Engineering"
        else -> "Electronics & Communication Engineering"
    }

    val baseSgpa = 8.15 + ((hash % 15) / 10.0)
    val sgpa = String.format("%.2f", baseSgpa.coerceAtMost(9.75)).toDouble()
    val cgpa = String.format("%.2f", (sgpa - 0.18).coerceAtLeast(6.8)).toDouble()

    val subjects = when (sem) {
        4 -> listOf(
            SubjectResult("100401", "Discrete Mathematics", 4, "A+", 27, 57, 84),
            SubjectResult("100402", "Computer Organization & Architecture", 4, "A+", 28, 56, 84),
            SubjectResult("100403", "Design and Analysis of Algorithms", 4, "O", 29, 62, 91),
            SubjectResult("100404", "Operating Systems", 4, "A", 26, 51, 77),
            SubjectResult("100405P", "Algorithms Laboratory", 2, "O", 48, 47, 95)
        )
        5 -> listOf(
            SubjectResult("100501", "Database Management Systems", 4, "A+", 28, 56, 84),
            SubjectResult("100502", "Operating Systems", 4, "A", 26, 52, 78),
            SubjectResult("100503", "Computer Networks", 4, "A+", 29, 58, 87),
            SubjectResult("100504", "Formal Language & Automata Theory", 3, "B+", 24, 46, 70),
            SubjectResult("100506P", "DBMS & SQL Laboratory", 2, "O", 48, 46, 94)
        )
        else -> listOf(
            SubjectResult("100101", "Engineering Mathematics", 4, "A+", 28, 58, 86),
            SubjectResult("100102", "Programming for Problem Solving", 4, "A+", 29, 56, 85),
            SubjectResult("100103", "Basic Electrical Engineering", 4, "A", 26, 50, 76),
            SubjectResult("100104", "Engineering Physics", 4, "B+", 24, 48, 72),
            SubjectResult("100105P", "Programming Lab", 2, "O", 49, 47, 96)
        )
    }

    return StudentResult(
        regNumber = regNo,
        rollNumber = regNo,
        studentName = "Rishan Raj",
        collegeName = college,
        branchName = branch,
        semester = sem,
        examSession = "End Semester Exam, 2026",
        sgpa = sgpa,
        cgpa = cgpa,
        status = "PASSED",
        subjects = subjects
    )
}
