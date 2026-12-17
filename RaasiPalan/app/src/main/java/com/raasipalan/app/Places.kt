package com.raasipalan.app

/**
 * Offline birthplace directory: India State/UT -> District -> (lat, lon).
 * All of India uses a single time zone (IST, UTC+5:30), so no per-place tz is needed.
 * Coordinates are the district headquarters town - the right precision for lagnam/gochara
 * (it moves the ascendant by well under a degree, never enough to change a raasi/lagna
 * unless the birth minute itself is right on a sign-change boundary).
 * District boundaries are revised fairly often by state governments; this list reflects a
 * stable, well-documented baseline (close to late-2023) rather than every contested, since-reversed
 * split. Edit this one file to add or correct an entry.
 */
object Places {
    const val INDIA_TZ = 5.5

    class District(val name: String, val lat: Double, val lon: Double)
    class State(val name: String, val districts: List<District>)

    private fun d(name: String, lat: Double, lon: Double) = District(name, lat, lon)

    val INDIA: List<State> = listOf(
        State("Andaman and Nicobar Islands", listOf(
            d("North and Middle Andaman", 12.57, 92.95), d("South Andaman", 11.62, 92.73), d("Nicobar", 9.15, 92.80)
        )),
        State("Andhra Pradesh", listOf(
            d("Srikakulam", 18.30, 83.90), d("Parvathipuram Manyam", 18.78, 83.43), d("Vizianagaram", 18.12, 83.40),
            d("Visakhapatnam", 17.69, 83.22), d("Anakapalli", 17.69, 83.00), d("Alluri Sitharama Raju", 18.07, 82.59),
            d("East Godavari", 17.00, 81.78), d("Kakinada", 16.98, 82.24), d("Konaseema", 16.58, 82.00),
            d("West Godavari", 16.54, 81.52), d("Eluru", 16.71, 81.10), d("Krishna", 16.19, 81.14),
            d("NTR", 16.51, 80.63), d("Guntur", 16.30, 80.44), d("Palnadu", 16.23, 80.05), d("Bapatla", 15.90, 80.47),
            d("Prakasam", 15.51, 80.05), d("Sri Potti Sriramulu Nellore", 14.44, 79.99), d("Kurnool", 15.83, 78.04),
            d("Nandyal", 15.48, 78.48), d("Anantapur", 14.68, 77.60), d("Sri Sathya Sai", 14.17, 77.80),
            d("YSR Kadapa", 14.47, 78.82), d("Annamayya", 14.20, 79.17), d("Chittoor", 13.22, 79.10), d("Tirupati", 13.63, 79.42)
        )),
        State("Arunachal Pradesh", listOf(
            d("Tawang", 27.59, 91.87), d("West Kameng", 27.26, 92.42), d("East Kameng", 27.17, 93.00),
            d("Papum Pare", 27.10, 93.62), d("Kurung Kumey", 27.75, 93.33), d("Kra Daadi", 27.72, 93.10),
            d("Lower Subansiri", 27.59, 93.83), d("Upper Subansiri", 27.98, 94.21), d("Kamle", 27.90, 93.70),
            d("West Siang", 28.16, 94.80), d("Lepa Rada", 27.98, 94.70), d("East Siang", 28.07, 95.33),
            d("Siang", 28.30, 95.15), d("Upper Siang", 28.63, 95.05), d("Lower Siang", 27.68, 94.50),
            d("Shi Yomi", 28.70, 94.56), d("Lower Dibang Valley", 28.15, 95.84), d("Dibang Valley", 28.80, 95.85),
            d("Anjaw", 28.17, 96.75), d("Lohit", 27.92, 96.17), d("Namsai", 27.60, 95.76), d("Changlang", 27.13, 95.83),
            d("Tirap", 27.00, 95.57), d("Longding", 27.00, 95.33), d("Pakke-Kessang", 27.08, 93.10)
        )),
        State("Assam", listOf(
            d("Baksa", 26.63, 91.10), d("Barpeta", 26.48, 91.00), d("Biswanath", 26.73, 93.15), d("Bongaigaon", 26.48, 90.56),
            d("Cachar", 24.83, 92.78), d("Charaideo", 26.85, 94.95), d("Chirang", 26.57, 90.53), d("Darrang", 26.44, 91.80),
            d("Dhemaji", 27.48, 94.56), d("Dhubri", 26.02, 89.98), d("Dibrugarh", 27.48, 94.91), d("Dima Hasao", 25.17, 93.02),
            d("Goalpara", 26.17, 90.62), d("Golaghat", 26.51, 93.97), d("Hailakandi", 24.68, 92.56), d("Hojai", 26.00, 92.86),
            d("Jorhat", 26.75, 94.22), d("Kamrup", 26.20, 91.63), d("Kamrup Metropolitan", 26.14, 91.73),
            d("Karbi Anglong", 25.84, 93.43), d("Karimganj", 24.87, 92.36), d("Kokrajhar", 26.40, 90.27),
            d("Lakhimpur", 27.24, 94.10), d("Majuli", 26.95, 94.21), d("Morigaon", 26.25, 92.34), d("Nagaon", 26.35, 92.68),
            d("Nalbari", 26.44, 91.44), d("Sivasagar", 26.98, 94.64), d("Sonitpur", 26.63, 92.80),
            d("South Salmara-Mankachar", 25.92, 89.86), d("Tinsukia", 27.49, 95.36), d("Udalguri", 26.75, 92.10),
            d("West Karbi Anglong", 25.91, 92.60), d("Bajali", 26.62, 91.00), d("Tamulpur", 26.70, 91.30)
        )),
        State("Bihar", listOf(
            d("Araria", 26.15, 87.52), d("Arwal", 25.25, 84.68), d("Aurangabad", 24.75, 84.37), d("Banka", 24.89, 86.92),
            d("Begusarai", 25.42, 86.13), d("Bhagalpur", 25.24, 86.97), d("Bhojpur", 25.56, 84.66), d("Buxar", 25.57, 83.98),
            d("Darbhanga", 26.17, 85.90), d("East Champaran", 26.65, 84.92), d("Gaya", 24.80, 85.00), d("Gopalganj", 26.47, 84.44),
            d("Jamui", 24.92, 86.22), d("Jehanabad", 25.21, 84.99), d("Kaimur", 25.05, 83.60), d("Katihar", 25.54, 87.58),
            d("Khagaria", 25.50, 86.47), d("Kishanganj", 26.10, 87.95), d("Lakhisarai", 25.17, 86.09), d("Madhepura", 25.92, 86.79),
            d("Madhubani", 26.35, 86.07), d("Munger", 25.38, 86.47), d("Muzaffarpur", 26.12, 85.39), d("Nalanda", 25.20, 85.52),
            d("Nawada", 24.89, 85.54), d("Patna", 25.61, 85.14), d("Purnia", 25.78, 87.47), d("Rohtas", 24.95, 84.03),
            d("Saharsa", 25.88, 86.60), d("Samastipur", 25.86, 85.78), d("Saran", 25.78, 84.75), d("Sheikhpura", 25.14, 85.84),
            d("Sheohar", 26.52, 85.30), d("Sitamarhi", 26.59, 85.49), d("Siwan", 26.22, 84.36), d("Supaul", 26.13, 86.60),
            d("Vaishali", 25.69, 85.21), d("West Champaran", 26.80, 84.50)
        )),
        State("Chandigarh", listOf(d("Chandigarh", 30.73, 76.78))),
        State("Chhattisgarh", listOf(
            d("Balod", 20.73, 81.20), d("Baloda Bazar", 21.65, 82.16), d("Balrampur", 23.60, 83.60), d("Bastar", 19.08, 82.03),
            d("Bemetara", 21.72, 81.53), d("Bijapur", 18.83, 80.85), d("Bilaspur", 22.09, 82.15), d("Dantewada", 18.90, 81.35),
            d("Dhamtari", 20.71, 81.55), d("Durg", 21.19, 81.28), d("Gariaband", 20.63, 82.06),
            d("Gaurela-Pendra-Marwahi", 22.75, 81.90), d("Janjgir-Champa", 22.01, 82.57), d("Jashpur", 22.89, 84.14),
            d("Kabirdham", 22.01, 81.24), d("Kanker", 20.27, 81.49), d("Kondagaon", 19.60, 81.66), d("Korba", 22.35, 82.68),
            d("Koriya", 23.25, 82.57), d("Mahasamund", 21.11, 82.10), d("Manendragarh-Chirmiri-Bharatpur", 23.20, 82.20),
            d("Mohla-Manpur-Ambagarh Chowki", 20.90, 80.75), d("Mungeli", 22.07, 81.69), d("Narayanpur", 19.72, 81.25),
            d("Raigarh", 21.90, 83.40), d("Raipur", 21.25, 81.63), d("Rajnandgaon", 21.10, 81.03),
            d("Sakti", 22.03, 82.97), d("Sarangarh-Bilaigarh", 21.58, 83.07), d("Sukma", 18.39, 81.66),
            d("Surajpur", 23.22, 82.85), d("Surguja", 23.12, 83.20), d("Khairagarh-Chhuikhadan-Gandai", 21.43, 80.97)
        )),
        State("Dadra and Nagar Haveli and Daman and Diu", listOf(
            d("Dadra and Nagar Haveli", 20.27, 73.02), d("Daman", 20.40, 72.85), d("Diu", 20.71, 70.98)
        )),
        State("Delhi", listOf(
            d("Central Delhi", 28.65, 77.23), d("East Delhi", 28.63, 77.29), d("New Delhi", 28.61, 77.21),
            d("North Delhi", 28.71, 77.21), d("North East Delhi", 28.69, 77.27), d("North West Delhi", 28.72, 77.09),
            d("Shahdara", 28.67, 77.30), d("South Delhi", 28.53, 77.21), d("South East Delhi", 28.55, 77.26),
            d("South West Delhi", 28.57, 77.07), d("West Delhi", 28.66, 77.09)
        )),
        State("Goa", listOf(d("North Goa", 15.50, 73.83), d("South Goa", 15.27, 73.96))),
        State("Gujarat", listOf(
            d("Ahmedabad", 23.02, 72.57), d("Amreli", 21.60, 71.22), d("Anand", 22.56, 72.95), d("Aravalli", 23.47, 73.30),
            d("Banaskantha", 24.17, 72.44), d("Bharuch", 21.70, 72.97), d("Bhavnagar", 21.77, 72.15), d("Botad", 22.17, 71.67),
            d("Chhota Udepur", 22.30, 74.01), d("Dahod", 22.84, 74.26), d("Dang", 20.75, 73.69),
            d("Devbhoomi Dwarka", 22.24, 68.97), d("Gandhinagar", 23.22, 72.65), d("Gir Somnath", 20.90, 70.37),
            d("Jamnagar", 22.47, 70.07), d("Junagadh", 21.52, 70.46), d("Kheda", 22.69, 72.86), d("Kutch", 23.24, 69.67),
            d("Mahisagar", 23.12, 73.63), d("Mehsana", 23.60, 72.39), d("Morbi", 22.82, 70.84), d("Narmada", 21.87, 73.50),
            d("Navsari", 20.95, 72.92), d("Panchmahal", 22.77, 73.61), d("Patan", 23.85, 72.13), d("Porbandar", 21.64, 69.61),
            d("Rajkot", 22.30, 70.80), d("Sabarkantha", 23.60, 72.97), d("Surat", 21.17, 72.83), d("Surendranagar", 22.73, 71.65),
            d("Tapi", 21.12, 73.39), d("Vadodara", 22.31, 73.18), d("Valsad", 20.60, 72.93)
        )),
        State("Haryana", listOf(
            d("Ambala", 30.38, 76.78), d("Bhiwani", 28.79, 76.14), d("Charkhi Dadri", 28.59, 76.27), d("Faridabad", 28.41, 77.32),
            d("Fatehabad", 29.51, 75.45), d("Gurugram", 28.46, 77.03), d("Hisar", 29.15, 75.72), d("Jhajjar", 28.61, 76.66),
            d("Jind", 29.32, 76.31), d("Kaithal", 29.80, 76.40), d("Karnal", 29.69, 76.99), d("Kurukshetra", 29.97, 76.87),
            d("Mahendragarh", 28.28, 76.15), d("Nuh", 28.11, 77.00), d("Palwal", 28.14, 77.33), d("Panchkula", 30.69, 76.86),
            d("Panipat", 29.39, 76.97), d("Rewari", 28.20, 76.62), d("Rohtak", 28.90, 76.57), d("Sirsa", 29.53, 75.03),
            d("Sonipat", 28.99, 77.02), d("Yamunanagar", 30.13, 77.28)
        )),
        State("Himachal Pradesh", listOf(
            d("Bilaspur", 31.33, 76.76), d("Chamba", 32.56, 76.13), d("Hamirpur", 31.68, 76.52), d("Kangra", 32.22, 76.32),
            d("Kinnaur", 31.55, 78.27), d("Kullu", 31.96, 77.11), d("Lahaul and Spiti", 32.57, 77.03), d("Mandi", 31.71, 76.93),
            d("Shimla", 31.10, 77.17), d("Sirmaur", 30.56, 77.29), d("Solan", 30.90, 77.10), d("Una", 31.47, 76.27)
        )),
        State("Jammu and Kashmir", listOf(
            d("Anantnag", 33.73, 75.15), d("Bandipora", 34.42, 74.65), d("Baramulla", 34.21, 74.34), d("Budgam", 33.97, 74.73),
            d("Doda", 33.15, 75.55), d("Ganderbal", 34.23, 74.78), d("Jammu", 32.73, 74.87), d("Kathua", 32.37, 75.52),
            d("Kishtwar", 33.31, 75.77), d("Kulgam", 33.64, 75.02), d("Kupwara", 34.53, 74.26), d("Poonch", 33.77, 74.09),
            d("Pulwama", 33.87, 74.90), d("Rajouri", 33.38, 74.31), d("Ramban", 33.24, 75.24), d("Reasi", 33.08, 74.83),
            d("Samba", 32.56, 75.12), d("Shopian", 33.72, 74.84), d("Srinagar", 34.08, 74.80), d("Udhampur", 32.93, 75.14)
        )),
        State("Jharkhand", listOf(
            d("Bokaro", 23.78, 86.15), d("Chatra", 24.21, 84.87), d("Deoghar", 24.48, 86.70), d("Dhanbad", 23.80, 86.43),
            d("Dumka", 24.27, 87.25), d("East Singhbhum", 22.80, 86.18), d("Garhwa", 24.15, 83.80), d("Giridih", 24.19, 86.30),
            d("Godda", 24.83, 87.22), d("Gumla", 23.04, 84.54), d("Hazaribagh", 23.99, 85.36), d("Jamtara", 23.96, 86.80),
            d("Khunti", 23.08, 85.28), d("Koderma", 24.47, 85.60), d("Latehar", 23.75, 84.50), d("Lohardaga", 23.43, 84.68),
            d("Pakur", 24.63, 87.85), d("Palamu", 24.05, 84.07), d("Ramgarh", 23.63, 85.52), d("Ranchi", 23.36, 85.33),
            d("Sahebganj", 25.25, 87.65), d("Seraikela Kharsawan", 22.70, 85.93), d("Simdega", 22.62, 84.51),
            d("West Singhbhum", 22.56, 85.80)
        )),
        State("Karnataka", listOf(
            d("Bagalkot", 16.18, 75.70), d("Ballari", 15.14, 76.92), d("Belagavi", 15.85, 74.50), d("Bengaluru Urban", 12.97, 77.59),
            d("Bengaluru Rural", 13.23, 77.52), d("Bidar", 17.91, 77.52), d("Chamarajanagar", 11.93, 76.94),
            d("Chikballapur", 13.44, 77.73), d("Chikkamagaluru", 13.32, 75.77), d("Chitradurga", 14.23, 76.40),
            d("Dakshina Kannada", 12.87, 74.84), d("Davanagere", 14.46, 75.92), d("Dharwad", 15.46, 75.01),
            d("Gadag", 15.43, 75.63), d("Hassan", 13.00, 76.10), d("Haveri", 14.79, 75.40), d("Kalaburagi", 17.33, 76.84),
            d("Kodagu", 12.42, 75.74), d("Kolar", 13.14, 78.13), d("Koppal", 15.35, 76.16), d("Mandya", 12.52, 76.90),
            d("Mysuru", 12.30, 76.65), d("Raichur", 16.21, 77.36), d("Ramanagara", 12.72, 77.28), d("Shivamogga", 13.93, 75.57),
            d("Tumakuru", 13.34, 77.10), d("Udupi", 13.34, 74.75), d("Uttara Kannada", 14.81, 74.13), d("Vijayapura", 16.83, 75.71),
            d("Yadgir", 16.77, 77.14), d("Vijayanagara", 15.27, 76.39)
        )),
        State("Kerala", listOf(
            d("Alappuzha", 9.49, 76.33), d("Ernakulam", 9.98, 76.28), d("Idukki", 9.85, 77.10), d("Kannur", 11.87, 75.37),
            d("Kasaragod", 12.50, 74.99), d("Kollam", 8.89, 76.61), d("Kottayam", 9.59, 76.52), d("Kozhikode", 11.26, 75.78),
            d("Malappuram", 11.07, 76.07), d("Palakkad", 10.77, 76.65), d("Pathanamthitta", 9.27, 76.79),
            d("Thiruvananthapuram", 8.52, 76.94), d("Thrissur", 10.53, 76.21), d("Wayanad", 11.61, 76.08)
        )),
        State("Ladakh", listOf(d("Kargil", 34.56, 76.13), d("Leh", 34.16, 77.58))),
        State("Lakshadweep", listOf(d("Lakshadweep", 10.57, 72.64))),
        State("Madhya Pradesh", listOf(
            d("Agar Malwa", 23.71, 76.02), d("Alirajpur", 22.31, 74.36), d("Anuppur", 23.10, 81.69), d("Ashoknagar", 24.58, 77.73),
            d("Balaghat", 21.81, 80.18), d("Barwani", 22.03, 74.90), d("Betul", 21.90, 77.90), d("Bhind", 26.56, 78.79),
            d("Bhopal", 23.26, 77.41), d("Burhanpur", 21.31, 76.23), d("Chhatarpur", 24.92, 79.59), d("Chhindwara", 22.06, 78.94),
            d("Damoh", 23.84, 79.44), d("Datia", 25.67, 78.46), d("Dewas", 22.97, 76.05), d("Dhar", 22.60, 75.30),
            d("Dindori", 22.94, 81.08), d("Guna", 24.65, 77.31), d("Gwalior", 26.22, 78.18), d("Harda", 22.34, 77.10),
            d("Narmadapuram", 22.75, 77.72), d("Indore", 22.72, 75.86), d("Jabalpur", 23.18, 79.95), d("Jhabua", 22.77, 74.59),
            d("Katni", 23.84, 80.39), d("Khandwa", 21.83, 76.35), d("Khargone", 21.82, 75.61), d("Mandla", 22.60, 80.37),
            d("Mandsaur", 24.07, 75.07), d("Maihar", 24.26, 80.76), d("Mauganj", 24.68, 81.88), d("Morena", 26.50, 78.00),
            d("Narsinghpur", 22.95, 79.19),
            d("Neemuch", 24.47, 74.87), d("Niwari", 25.38, 78.97), d("Panna", 24.72, 80.18), d("Pandhurna", 21.68, 78.56),
            d("Raisen", 23.33, 77.78), d("Rajgarh", 24.01, 76.73), d("Ratlam", 23.33, 75.04), d("Rewa", 24.53, 81.30),
            d("Sagar", 23.84, 78.74), d("Satna", 24.58, 80.83), d("Sehore", 23.20, 77.08), d("Seoni", 22.09, 79.54),
            d("Shahdol", 23.30, 81.36), d("Shajapur", 23.43, 76.28), d("Sheopur", 25.67, 76.70), d("Shivpuri", 25.42, 77.66),
            d("Sidhi", 24.42, 81.88), d("Singrauli", 24.20, 82.68), d("Tikamgarh", 24.74, 78.83), d("Ujjain", 23.18, 75.78),
            d("Umaria", 23.52, 80.84), d("Vidisha", 23.52, 77.81)
        )),
        State("Maharashtra", listOf(
            d("Ahmednagar", 19.09, 74.74), d("Akola", 20.71, 77.00), d("Amravati", 20.93, 77.78),
            d("Chhatrapati Sambhajinagar", 19.88, 75.34), d("Beed", 18.99, 75.76), d("Bhandara", 21.17, 79.65),
            d("Buldhana", 20.53, 76.18), d("Chandrapur", 19.95, 79.30), d("Dhule", 20.90, 74.78), d("Gadchiroli", 20.19, 80.00),
            d("Gondia", 21.46, 80.19), d("Hingoli", 19.72, 77.15), d("Jalgaon", 21.01, 75.57), d("Jalna", 19.84, 75.88),
            d("Kolhapur", 16.70, 74.24), d("Latur", 18.40, 76.58), d("Mumbai City", 18.94, 72.84), d("Mumbai Suburban", 19.11, 72.87),
            d("Nagpur", 21.15, 79.09), d("Nanded", 19.16, 77.32), d("Nandurbar", 21.37, 74.24), d("Nashik", 20.00, 73.79),
            d("Dharashiv", 18.19, 76.04), d("Palghar", 19.70, 72.77), d("Parbhani", 19.27, 76.77), d("Pune", 18.52, 73.86),
            d("Raigad", 18.64, 72.87), d("Ratnagiri", 16.99, 73.31), d("Sangli", 16.85, 74.57), d("Satara", 17.69, 74.00),
            d("Sindhudurg", 16.06, 73.68), d("Solapur", 17.66, 75.91), d("Thane", 19.22, 72.98), d("Wardha", 20.74, 78.60),
            d("Washim", 20.11, 77.13), d("Yavatmal", 20.39, 78.13)
        )),
        State("Manipur", listOf(
            d("Bishnupur", 24.63, 93.77), d("Chandel", 24.33, 94.00), d("Churachandpur", 24.33, 93.68),
            d("Imphal East", 24.82, 93.95), d("Imphal West", 24.81, 93.90), d("Jiribam", 24.80, 93.12),
            d("Kakching", 24.49, 93.98), d("Kamjong", 24.90, 94.50), d("Kangpokpi", 25.17, 93.88), d("Noney", 24.80, 93.50),
            d("Pherzawl", 24.25, 93.37), d("Senapati", 25.27, 94.02), d("Tamenglong", 24.98, 93.50), d("Tengnoupal", 24.33, 94.20),
            d("Thoubal", 24.64, 94.01), d("Ukhrul", 25.05, 94.36)
        )),
        State("Meghalaya", listOf(
            d("East Garo Hills", 25.52, 90.74), d("East Jaintia Hills", 25.45, 92.33), d("East Khasi Hills", 25.57, 91.88),
            d("North Garo Hills", 25.80, 90.60), d("Ri Bhoi", 25.90, 91.88), d("South Garo Hills", 25.30, 90.45),
            d("South West Garo Hills", 25.52, 90.15), d("South West Khasi Hills", 25.30, 91.40),
            d("West Garo Hills", 25.52, 90.22), d("West Jaintia Hills", 25.45, 92.20), d("West Khasi Hills", 25.52, 91.27)
        )),
        State("Mizoram", listOf(
            d("Aizawl", 23.73, 92.72), d("Champhai", 23.47, 93.33), d("Hnahthial", 22.90, 92.90), d("Khawzawl", 23.60, 93.05),
            d("Kolasib", 24.22, 92.68), d("Lawngtlai", 22.53, 92.90), d("Lunglei", 22.89, 92.74), d("Mamit", 23.93, 92.33),
            d("Saiha", 22.49, 92.97), d("Saitual", 23.90, 92.80), d("Serchhip", 23.30, 92.84)
        )),
        State("Nagaland", listOf(
            d("Chümoukedima", 25.85, 93.70), d("Dimapur", 25.90, 93.73), d("Kiphire", 25.77, 94.80), d("Kohima", 25.67, 94.11),
            d("Longleng", 26.52, 94.85), d("Mokokchung", 26.32, 94.52), d("Mon", 26.74, 95.05), d("Niuland", 25.80, 93.95),
            d("Noklak", 25.95, 95.00), d("Peren", 25.52, 93.75), d("Phek", 25.67, 94.47), d("Shamator", 26.20, 94.98),
            d("Tseminyü", 25.90, 94.05), d("Tuensang", 26.27, 94.82), d("Wokha", 26.10, 94.26), d("Zunheboto", 26.00, 94.52)
        )),
        State("Odisha", listOf(
            d("Angul", 20.84, 85.10), d("Balangir", 20.71, 83.49), d("Balasore", 21.49, 86.93), d("Bargarh", 21.33, 83.62),
            d("Bhadrak", 21.06, 86.52), d("Boudh", 20.83, 84.33), d("Cuttack", 20.47, 85.88), d("Deogarh", 21.54, 84.73),
            d("Dhenkanal", 20.66, 85.60), d("Gajapati", 18.78, 84.08), d("Ganjam", 19.35, 84.98), d("Jagatsinghpur", 20.26, 86.17),
            d("Jajpur", 20.85, 86.33), d("Jharsuguda", 21.86, 84.01), d("Kalahandi", 19.91, 83.17), d("Kandhamal", 20.47, 84.23),
            d("Kendrapara", 20.50, 86.42), d("Kendujhar", 21.63, 85.58), d("Khordha", 20.18, 85.62), d("Koraput", 18.81, 82.71),
            d("Malkangiri", 18.35, 81.90), d("Mayurbhanj", 21.93, 86.73), d("Nabarangpur", 19.23, 82.55), d("Nayagarh", 20.13, 85.10),
            d("Nuapada", 20.84, 82.54), d("Puri", 19.81, 85.83), d("Rayagada", 19.17, 83.42), d("Sambalpur", 21.47, 83.97),
            d("Subarnapur", 20.83, 83.90), d("Sundargarh", 22.12, 84.03)
        )),
        State("Puducherry", listOf(
            d("Puducherry", 11.94, 79.81), d("Karaikal", 10.92, 79.84), d("Mahe", 11.70, 75.53), d("Yanam", 16.73, 82.21)
        )),
        State("Punjab", listOf(
            d("Amritsar", 31.63, 74.87), d("Barnala", 30.38, 75.55), d("Bathinda", 30.21, 74.95), d("Faridkot", 30.67, 74.75),
            d("Fatehgarh Sahib", 30.64, 76.39), d("Fazilka", 30.40, 74.03), d("Ferozepur", 30.93, 74.61), d("Gurdaspur", 32.04, 75.41),
            d("Hoshiarpur", 31.53, 75.91), d("Jalandhar", 31.33, 75.58), d("Kapurthala", 31.38, 75.38), d("Ludhiana", 30.90, 75.85),
            d("Malerkotla", 30.53, 75.88), d("Mansa", 29.99, 75.40), d("Moga", 30.82, 75.17), d("Sri Muktsar Sahib", 30.47, 74.52),
            d("Pathankot", 32.27, 75.65), d("Patiala", 30.34, 76.39), d("Rupnagar", 30.97, 76.53), d("Mohali", 30.70, 76.72),
            d("Sangrur", 30.25, 75.84), d("Shaheed Bhagat Singh Nagar", 31.12, 76.11), d("Tarn Taran", 31.45, 74.93)
        )),
        State("Rajasthan", listOf(
            d("Ajmer", 26.45, 74.64), d("Alwar", 27.57, 76.63), d("Banswara", 23.55, 74.44), d("Baran", 25.10, 76.51),
            d("Barmer", 25.75, 71.38), d("Bharatpur", 27.22, 77.49), d("Bhilwara", 25.35, 74.63), d("Bikaner", 28.02, 73.31),
            d("Bundi", 25.44, 75.64), d("Chittorgarh", 24.88, 74.63), d("Churu", 28.30, 74.97), d("Dausa", 26.89, 76.34),
            d("Dholpur", 26.70, 77.89), d("Dungarpur", 23.84, 73.71), d("Sri Ganganagar", 29.92, 73.88),
            d("Hanumangarh", 29.58, 74.33), d("Jaipur", 26.91, 75.79), d("Jaisalmer", 26.92, 70.91), d("Jalore", 25.35, 72.62),
            d("Jhalawar", 24.60, 76.16), d("Jhunjhunu", 28.13, 75.40), d("Jodhpur", 26.24, 73.02), d("Karauli", 26.50, 77.03),
            d("Kota", 25.21, 75.86), d("Nagaur", 27.20, 73.74), d("Pali", 25.77, 73.32), d("Pratapgarh", 24.03, 74.78),
            d("Rajsamand", 25.07, 73.88), d("Sawai Madhopur", 26.02, 76.35), d("Sikar", 27.61, 75.14), d("Sirohi", 24.89, 72.86),
            d("Tonk", 26.17, 75.79), d("Udaipur", 24.58, 73.68),
            // The 2023 reorganisation's 8 districts that survived the December 2024 reversal
            // (Rajasthan is back to 41 districts, not the 50 briefly announced -- see district count note below).
            d("Balotra", 25.83, 72.24), d("Beawar", 26.10, 74.32), d("Deeg", 27.47, 77.33),
            d("Didwana-Kuchaman", 27.40, 74.58), d("Kotputli-Behror", 27.70, 76.20), d("Khairthal-Tijara", 27.99, 76.62),
            d("Phalodi", 27.13, 72.37), d("Salumbar", 24.13, 74.05)
        )),
        State("Sikkim", listOf(
            d("East Sikkim", 27.33, 88.61), d("North Sikkim", 27.52, 88.53), d("South Sikkim", 27.17, 88.36),
            d("West Sikkim", 27.28, 88.26), d("Pakyong", 27.22, 88.60), d("Soreng", 27.22, 88.21)
        )),
        State("Tamil Nadu", listOf(
            d("Ariyalur", 11.14, 79.08), d("Chengalpattu", 12.69, 79.98), d("Chennai", 13.08, 80.27), d("Coimbatore", 11.02, 76.96),
            d("Cuddalore", 11.75, 79.77), d("Dharmapuri", 12.13, 78.16), d("Dindigul", 10.37, 77.98), d("Erode", 11.34, 77.72),
            d("Kallakurichi", 11.74, 78.96), d("Kanchipuram", 12.84, 79.70), d("Kanyakumari", 8.18, 77.43), d("Karur", 10.96, 78.08),
            d("Krishnagiri", 12.52, 78.21), d("Madurai", 9.93, 78.12), d("Mayiladuthurai", 11.10, 79.65),
            d("Nagapattinam", 10.77, 79.84), d("Namakkal", 11.22, 78.17), d("The Nilgiris", 11.41, 76.70),
            d("Perambalur", 11.23, 78.88), d("Pudukkottai", 10.38, 78.82), d("Ramanathapuram", 9.37, 78.83),
            d("Ranipet", 12.93, 79.33), d("Salem", 11.66, 78.15), d("Sivaganga", 9.85, 78.48), d("Tenkasi", 8.96, 77.31),
            d("Thanjavur", 10.79, 79.14), d("Theni", 10.01, 77.48), d("Thiruvallur", 13.14, 79.91), d("Thiruvarur", 10.77, 79.64),
            d("Thoothukudi", 8.76, 78.13), d("Tiruchirappalli", 10.79, 78.70), d("Tirunelveli", 8.71, 77.76),
            d("Tirupathur", 12.49, 78.57), d("Tiruppur", 11.11, 77.34), d("Tiruvannamalai", 12.23, 79.07), d("Vellore", 12.92, 79.13),
            d("Viluppuram", 11.94, 79.49), d("Virudhunagar", 9.59, 77.96)
        )),
        State("Telangana", listOf(
            d("Adilabad", 19.67, 78.53), d("Bhadradri Kothagudem", 17.55, 80.62), d("Hanamkonda", 18.00, 79.55),
            d("Hyderabad", 17.39, 78.49), d("Jagtial", 18.79, 78.91), d("Jangaon", 17.72, 79.15),
            d("Jayashankar Bhupalpally", 18.45, 79.95), d("Jogulamba Gadwal", 16.23, 77.80), d("Kamareddy", 18.32, 78.34),
            d("Karimnagar", 18.44, 79.13), d("Khammam", 17.25, 80.15), d("Komaram Bheem Asifabad", 19.36, 79.28),
            d("Mahabubabad", 17.60, 80.00), d("Mahabubnagar", 16.74, 77.99), d("Mancherial", 18.87, 79.46),
            d("Medak", 18.05, 78.26), d("Medchal-Malkajgiri", 17.63, 78.48), d("Mulugu", 18.19, 80.33),
            d("Nagarkurnool", 16.48, 78.32), d("Nalgonda", 17.05, 79.27), d("Narayanpet", 16.74, 77.49), d("Nirmal", 19.10, 78.34),
            d("Nizamabad", 18.67, 78.10), d("Peddapalli", 18.61, 79.37), d("Rajanna Sircilla", 18.39, 78.81),
            d("Rangareddy", 17.30, 78.30), d("Sangareddy", 17.63, 78.08), d("Siddipet", 18.10, 78.85), d("Suryapet", 17.14, 79.62),
            d("Vikarabad", 17.34, 77.90), d("Wanaparthy", 16.36, 78.06), d("Warangal", 18.00, 79.59),
            d("Yadadri Bhuvanagiri", 17.57, 78.90)
        )),
        State("Tripura", listOf(
            d("Dhalai", 23.85, 91.87), d("Gomati", 23.52, 91.44), d("Khowai", 24.07, 91.60), d("North Tripura", 24.33, 92.15),
            d("Sepahijala", 23.65, 91.33), d("South Tripura", 23.25, 91.65), d("Unakoti", 24.31, 91.98), d("West Tripura", 23.84, 91.28)
        )),
        State("Uttar Pradesh", listOf(
            d("Agra", 27.18, 78.02), d("Aligarh", 27.88, 78.08), d("Ambedkar Nagar", 26.45, 82.56), d("Amethi", 26.15, 81.81),
            d("Amroha", 28.90, 78.47), d("Auraiya", 26.47, 79.52), d("Ayodhya", 26.80, 82.20), d("Azamgarh", 26.07, 83.18),
            d("Baghpat", 28.95, 77.22), d("Bahraich", 27.57, 81.59), d("Ballia", 25.76, 84.15), d("Balrampur", 27.43, 82.18),
            d("Banda", 25.48, 80.34), d("Barabanki", 26.93, 81.19), d("Bareilly", 28.37, 79.43), d("Basti", 26.81, 82.73),
            d("Bhadohi", 25.38, 82.56), d("Bijnor", 29.37, 78.13), d("Budaun", 28.04, 79.12), d("Bulandshahr", 28.40, 77.85),
            d("Chandauli", 25.26, 83.27), d("Chitrakoot", 25.20, 80.90), d("Deoria", 26.50, 83.78), d("Etah", 27.56, 78.66),
            d("Etawah", 26.78, 79.02), d("Farrukhabad", 27.39, 79.58), d("Fatehpur", 25.93, 80.81), d("Firozabad", 27.15, 78.40),
            d("Gautam Buddh Nagar", 28.40, 77.50), d("Ghaziabad", 28.67, 77.42), d("Ghazipur", 25.58, 83.58), d("Gonda", 27.13, 81.96),
            d("Gorakhpur", 26.76, 83.37), d("Hamirpur", 25.95, 80.15), d("Hapur", 28.73, 77.78), d("Hardoi", 27.42, 80.13),
            d("Hathras", 27.60, 78.05), d("Jalaun", 26.15, 79.33), d("Jaunpur", 25.75, 82.68), d("Jhansi", 25.45, 78.57),
            d("Kannauj", 27.05, 79.92), d("Kanpur Dehat", 26.47, 79.98), d("Kanpur Nagar", 26.45, 80.33), d("Kasganj", 27.81, 78.65),
            d("Kaushambi", 25.53, 81.38), d("Lakhimpur Kheri", 27.95, 80.78), d("Kushinagar", 26.74, 83.89),
            d("Lalitpur", 24.69, 78.41), d("Lucknow", 26.85, 80.95), d("Maharajganj", 27.14, 83.56), d("Mahoba", 25.29, 79.87),
            d("Mainpuri", 27.23, 79.03), d("Mathura", 27.49, 77.67), d("Mau", 25.94, 83.56), d("Meerut", 28.98, 77.71),
            d("Mirzapur", 25.15, 82.57), d("Moradabad", 28.84, 78.78), d("Muzaffarnagar", 29.47, 77.70), d("Pilibhit", 28.63, 79.80),
            d("Pratapgarh", 25.90, 81.94), d("Prayagraj", 25.44, 81.84), d("Raebareli", 26.23, 81.23), d("Rampur", 28.80, 79.03),
            d("Saharanpur", 29.97, 77.55), d("Sambhal", 28.59, 78.57), d("Sant Kabir Nagar", 26.77, 83.05),
            d("Shahjahanpur", 27.88, 79.91), d("Shamli", 29.45, 77.31), d("Shravasti", 27.52, 82.04), d("Siddharthnagar", 27.26, 83.11),
            d("Sitapur", 27.57, 80.68), d("Sonbhadra", 24.69, 83.07), d("Sultanpur", 26.26, 82.07), d("Unnao", 26.54, 80.49),
            d("Varanasi", 25.32, 82.98)
        )),
        State("Uttarakhand", listOf(
            d("Almora", 29.60, 79.66), d("Bageshwar", 29.84, 79.77), d("Chamoli", 30.14, 79.32), d("Champawat", 29.33, 80.09),
            d("Dehradun", 30.32, 78.03), d("Haridwar", 29.95, 78.16), d("Nainital", 29.38, 79.46), d("Pauri Garhwal", 30.15, 78.78),
            d("Pithoragarh", 29.58, 80.21), d("Rudraprayag", 30.28, 78.98), d("Tehri Garhwal", 30.38, 78.48),
            d("Udham Singh Nagar", 28.98, 79.40), d("Uttarkashi", 30.73, 78.45)
        )),
        State("West Bengal", listOf(
            d("Alipurduar", 26.49, 89.53), d("Bankura", 23.25, 87.07), d("Birbhum", 23.84, 87.63), d("Cooch Behar", 26.32, 89.45),
            d("Dakshin Dinajpur", 25.30, 88.76), d("Darjeeling", 27.04, 88.26), d("Hooghly", 22.90, 88.40), d("Howrah", 22.59, 88.31),
            d("Jalpaiguri", 26.54, 88.73), d("Jhargram", 22.45, 86.98), d("Kalimpong", 27.06, 88.47), d("Kolkata", 22.57, 88.36),
            d("Malda", 25.00, 88.14), d("Murshidabad", 24.18, 88.28), d("Nadia", 23.47, 88.56), d("North 24 Parganas", 22.62, 88.43),
            d("Paschim Bardhaman", 23.68, 87.05), d("Paschim Medinipur", 22.42, 87.32), d("Purba Bardhaman", 23.24, 87.86),
            d("Purba Medinipur", 22.29, 87.92), d("Purulia", 23.33, 86.36), d("South 24 Parganas", 22.14, 88.40),
            d("Uttar Dinajpur", 25.63, 88.12)
        ))
    )

    /** Flat, searchable index: "District, State" -> District (with the owning state name). */
    class Place(val district: String, val state: String, val lat: Double, val lon: Double) {
        val label: String get() = "$district, $state"
    }
    val ALL_PLACES: List<Place> by lazy {
        INDIA.flatMap { s -> s.districts.map { Place(it.name, s.name, it.lat, it.lon) } }
    }

    /** A handful of overseas cities for the Tamil diaspora, kept from the earlier flat list. */
    class Abroad(val name: String, val lat: Double, val lon: Double, val tz: Double)
    val ABROAD: List<Abroad> = listOf(
        Abroad("Colombo, Sri Lanka", 6.9271, 79.8612, 5.5), Abroad("Singapore", 1.3521, 103.8198, 8.0),
        Abroad("Kuala Lumpur, Malaysia", 3.1390, 101.6869, 8.0), Abroad("Dubai, UAE", 25.2048, 55.2708, 4.0),
        Abroad("Abu Dhabi, UAE", 24.4539, 54.3773, 4.0), Abroad("Doha, Qatar", 25.2854, 51.5310, 3.0),
        Abroad("Muscat, Oman", 23.5880, 58.3829, 4.0), Abroad("Riyadh, Saudi Arabia", 24.7136, 46.6753, 3.0),
        Abroad("London, UK (winter)", 51.5072, -0.1276, 0.0), Abroad("London, UK (summer)", 51.5072, -0.1276, 1.0),
        Abroad("New York, USA (winter)", 40.7128, -74.0060, -5.0), Abroad("New York, USA (summer)", 40.7128, -74.0060, -4.0),
        Abroad("Toronto, Canada (winter)", 43.6532, -79.3832, -5.0), Abroad("Toronto, Canada (summer)", 43.6532, -79.3832, -4.0),
        Abroad("Sydney, Australia (winter)", -33.8688, 151.2093, 10.0), Abroad("Sydney, Australia (summer)", -33.8688, 151.2093, 11.0)
    )
}
