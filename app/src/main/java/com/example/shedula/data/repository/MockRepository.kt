package com.example.shedula.data.repository

import com.example.shedula.data.model.*
import com.example.shedula.R

object MockRepository {

    val doctors = listOf(
        Doctor(
            id = "D1",
            name = "Dr. Ananya Sharma",
            specialization = "Cardiologist",
            hospital = "Apollo Hospitals",
            rating = 4.8,
            reviewCount = 1240,
            experience = 15,
            patientCount = 5000,
            about = "Senior consultant cardiologist with expertise in interventional cardiology and heart failure management.",
            services = listOf("ECHO", "TMT", "Angioplasty", "Holter Monitoring"),
            fee = 800,
            imageInitials = "AS",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Bangalore",
            languages = listOf("English", "Hindi")
        ),
        Doctor(
            id = "D2",
            name = "Dr. Rahul Verma",
            specialization = "Orthopedic Surgeon",
            hospital = "Fortis Hospital",
            rating = 4.7,
            reviewCount = 850,
            experience = 12,
            patientCount = 3500,
            about = "Specialist in joint replacement and sports injuries with focus on minimally invasive surgery.",
            services = listOf("Joint Replacement", "Arthroscopy", "Fracture Care"),
            fee = 1000,
            imageInitials = "RV",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = false,
            location = "Delhi",
            languages = listOf("English", "Hindi")
        ),
        Doctor(
            id = "D3",
            name = "Dr. Priya Reddy",
            specialization = "Dermatologist",
            hospital = "KIMS Hospital",
            rating = 4.9,
            reviewCount = 2100,
            experience = 10,
            patientCount = 4200,
            about = "Expert in clinical and aesthetic dermatology with advanced training in laser treatments.",
            services = listOf("Skin Allergy", "Acne Treatment", "Laser Therapy"),
            fee = 600,
            imageInitials = "PR",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Hyderabad",
            languages = listOf("English", "Telugu")
        ),
        Doctor(
            id = "D4",
            name = "Dr. Vikram Iyer",
            specialization = "Neurologist",
            hospital = "Manipal Hospital",
            rating = 4.6,
            reviewCount = 980,
            experience = 14,
            patientCount = 4100,
            about = "Expert in stroke management and epilepsy treatment.",
            services = listOf("EEG", "Stroke Care", "Migraine Treatment"),
            fee = 900,
            imageInitials = "VI",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Chennai",
            languages = listOf("English", "Tamil")
        ),
        Doctor(
            id = "D5",
            name = "Dr. Meera Kapoor",
            specialization = "Pediatrician",
            hospital = "Rainbow Children's Hospital",
            rating = 4.9,
            reviewCount = 1500,
            experience = 11,
            patientCount = 6200,
            about = "Specialist in child growth, vaccinations and neonatal care.",
            services = listOf("Vaccination", "Newborn Care", "Child Nutrition"),
            fee = 700,
            imageInitials = "MK",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Mumbai",
            languages = listOf("English", "Hindi")
        ),
        Doctor(
            id = "D6",
            name = "Dr. Sneha Nair",
            specialization = "Gynecologist",
            hospital = "Cloudnine Hospital",
            rating = 4.8,
            reviewCount = 1320,
            experience = 13,
            patientCount = 5300,
            about = "Expert in high-risk pregnancies and infertility treatments.",
            services = listOf("Pregnancy Care", "PCOS Treatment", "Infertility"),
            fee = 850,
            imageInitials = "SN",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = false,
            location = "Bangalore",
            languages = listOf("English", "Malayalam")
        ),
        Doctor(
            id = "D7",
            name = "Dr. Arjun Mehta",
            specialization = "General Physician",
            hospital = "Max Healthcare",
            rating = 4.5,
            reviewCount = 760,
            experience = 9,
            patientCount = 3000,
            about = "Primary care specialist for common illnesses and preventive health.",
            services = listOf("Fever", "Diabetes Care", "Hypertension"),
            fee = 500,
            imageInitials = "AM",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Delhi",
            languages = listOf("English", "Hindi")
        ),
        Doctor(
            id = "D8",
            name = "Dr. Rohit Desai",
            specialization = "ENT Specialist",
            hospital = "Care Hospitals",
            rating = 4.7,
            reviewCount = 640,
            experience = 10,
            patientCount = 2700,
            about = "Expert in sinus surgery and hearing disorders.",
            services = listOf("Sinus Surgery", "Hearing Test", "Tonsillitis"),
            fee = 650,
            imageInitials = "RD",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Hyderabad",
            languages = listOf("English", "Hindi")
        ),
        Doctor(
            id = "D9",
            name = "Dr. Kavita Joshi",
            specialization = "Psychiatrist",
            hospital = "MindCare Clinic",
            rating = 4.9,
            reviewCount = 1100,
            experience = 16,
            patientCount = 4500,
            about = "Specialist in anxiety, depression and stress management.",
            services = listOf("Anxiety Treatment", "Depression Care", "Therapy"),
            fee = 1200,
            imageInitials = "KJ",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = false,
            location = "Pune",
            languages = listOf("English", "Hindi")
        ),
        Doctor(
            id = "D10",
            name = "Dr. Sanjay Kulkarni",
            specialization = "Gastroenterologist",
            hospital = "Global Hospitals",
            rating = 4.6,
            reviewCount = 820,
            experience = 12,
            patientCount = 3800,
            about = "Expert in liver diseases and digestive disorders.",
            services = listOf("Endoscopy", "Liver Care", "IBS Treatment"),
            fee = 950,
            imageInitials = "SK",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Chennai",
            languages = listOf("English", "Tamil")
        ),
        Doctor(
            id = "D11",
            name = "Dr. Neha Singh",
            specialization = "Ophthalmologist",
            hospital = "Sankara Eye Hospital",
            rating = 4.8,
            reviewCount = 1020,
            experience = 10,
            patientCount = 4600,
            about = "Expert in cataract surgery and retina care.",
            services = listOf("Cataract Surgery", "Retina Care", "Eye Checkup"),
            fee = 700,
            imageInitials = "NS",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Coimbatore",
            languages = listOf("English", "Hindi")
        ),
        Doctor(
            id = "D12",
            name = "Dr. Imran Khan",
            specialization = "Urologist",
            hospital = "Medanta Hospital",
            rating = 4.7,
            reviewCount = 680,
            experience = 14,
            patientCount = 3500,
            about = "Specialist in kidney stones and prostate disorders.",
            services = listOf("Kidney Stones", "Prostate Care", "UTI Treatment"),
            fee = 1000,
            imageInitials = "IK",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = false,
            location = "Gurgaon",
            languages = listOf("English", "Hindi")
        ),
        Doctor(
            id = "D13",
            name = "Dr. Aditi Rao",
            specialization = "Endocrinologist",
            hospital = "Apollo Hospitals",
            rating = 4.9,
            reviewCount = 950,
            experience = 12,
            patientCount = 4100,
            about = "Expert in diabetes, thyroid and hormonal disorders.",
            services = listOf("Diabetes Care", "Thyroid Treatment", "Hormonal Therapy"),
            fee = 900,
            imageInitials = "AR",
            imageResId = R.drawable.doctor_placeholder,
            availableToday = true,
            location = "Bangalore",
            languages = listOf("English", "Hindi")
        )
    )

    val appointments = listOf(
        Appointment(
            id = "APT-1712345678000",
            doctorId = "D1",
            doctorName = "Dr. Ananya Sharma",
            doctorSpecialization = "Cardiologist",
            doctorInitials = "AS",
            date = "03 March, 26",
            time = "10:30 AM",
            hospital = "Apollo Hospitals",
            consultingType = ConsultingType.CLINIC,
            patientName = "Rahul Teja",
            fee = 800,
            status = AppointmentStatus.UPCOMING,
            paymentStatus = PaymentStatus.PAID,
            paymentMethod = PaymentMethod.UPI
        ),
        Appointment(
            id = "APT-1711223344000",
            doctorId = "D3",
            doctorName = "Dr. Priya Reddy",
            doctorSpecialization = "Dermatologist",
            doctorInitials = "PR",
            date = "15 January, 26",
            time = "04:00 PM",
            hospital = "KIMS Hospital",
            consultingType = ConsultingType.ONLINE,
            patientName = "Rahul Teja",
            fee = 600,
            status = AppointmentStatus.PAST,
            paymentStatus = PaymentStatus.PAID,
            paymentMethod = PaymentMethod.UPI
        )
    )

    val familyMembers = listOf(
        FamilyMember("F1", "Sita Teja", "Mother", 52, "ST"),
        FamilyMember("F2", "Ravi Teja", "Father", 58, "RT"),
        FamilyMember("F3", "Anjali Teja", "Sister", 24, "AT")
    )

    val supportTickets = listOf(
        SupportTicket("T1", "#INC123", "Payment Failed", "Amount deducted but booking not confirmed", TicketStatus.OPEN, "22 Feb, 2026"),
        SupportTicket("T2", "#INC098", "Reschedule Issue", "Cannot change date for my appointment", TicketStatus.RESOLVED, "10 Feb, 2026")
    )

    val chatMessages = listOf(
        ChatMessage("M1", "Hello Dr. Sharma, I have been feeling slight chest pain since yesterday.", false, "10:00 AM", "Ananya"),
        ChatMessage("M2", "Hi Rahul, are you experiencing any breathlessness or sweating along with the pain?", false, "10:02 AM", "Ananya"),
        ChatMessage("M3", "Yes, a little bit when I walk for too long.", true, "10:05 AM", "You")
    )

    val timeSlots = listOf(
        "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM",
        "01:00 PM", "02:00 PM", "03:00 PM", "03:30 PM",
        "05:00 PM", "05:30 PM", "06:00 PM", "06:30 PM"
    )

    fun getDoctorById(id: String) =
        doctors.find { it.id == id }

    fun getAppointmentById(id: String) =
        appointments.find { it.id == id }

    fun searchDoctors(query: String) =
        doctors.filter {
            it.name.contains(query, true) ||
                    it.specialization.contains(query, true)
        }
}
