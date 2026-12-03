package com.example.snapboxmobileapp.data

import com.example.snapboxmobileapp.data.local.*

suspend fun populateSampleDataIfNeeded(db: AppDatabase) {
    val holderDao = db.holderDao()
    if (holderDao.getCount() > 0) return

    val categoryDao = db.categoryDao()
    val assetDao = db.assetDao()
    val assignmentDao = db.assignmentDao()

    // 1. Categories
    val mediaId = categoryDao.upsert(CategoryEntity(name = "Media", description = "Media & Projection equipment"))
    val musicId = categoryDao.upsert(CategoryEntity(name = "Music", description = "Instruments & Audio gear"))
    val adminId = categoryDao.upsert(CategoryEntity(name = "Admin", description = "Office equipment"))

    // 2. Holders (matching the screenshot)
    val h1 = holderDao.upsert(HolderEntity(firstName = "Flora Mayumi", lastName = "Sakura", email = "floramsakura@gmail.com", ministry = "Media Ministry", contactNumber = "0917 123 4567"))
    val h2 = holderDao.upsert(HolderEntity(firstName = "Marco", lastName = "Dela Cruz", email = "marcodc@gmail.com", ministry = "Music Ministry", contactNumber = "0918 555 0142"))
    val h3 = holderDao.upsert(HolderEntity(firstName = "Paolo", lastName = "Santos", email = "paolosantos@gmail.com", ministry = "Ushering", contactNumber = "0905 441 7720"))
    val h4 = holderDao.upsert(HolderEntity(firstName = "Anna", lastName = "Reyes", email = "annareyes@gmail.com", ministry = "Youth Ministry", contactNumber = "0927 300 8891"))
    val h5 = holderDao.upsert(HolderEntity(firstName = "Grace", lastName = "Villanueva", email = "gvillanueva@gmail.com", ministry = "Admin Office", contactNumber = "0916 202 3345"))

    // 3. Assets
    val a1 = assetDao.upsert(AssetEntity(name = "Projector", labelCode = "SAM-00123", unitNumber = "00123", categoryId = mediaId, model = "Epson Pro EX9210", status = AssetStatus.CHECKED_OUT, location = "Media Room"))
    val a2 = assetDao.upsert(AssetEntity(name = "Wireless Mic", labelCode = "SAM-00124", unitNumber = "00124", categoryId = musicId, model = "Shure SLX24/SM58", status = AssetStatus.CHECKED_OUT, location = "Stage"))
    val a3 = assetDao.upsert(AssetEntity(name = "Stage Monitor", labelCode = "SAM-00125", unitNumber = "00125", categoryId = musicId, model = "JCB 12-inch Floor Wedge", status = AssetStatus.CHECKED_OUT, location = "Stage"))
    val a4 = assetDao.upsert(AssetEntity(name = "Guitar Amp", labelCode = "SAM-00126", unitNumber = "00126", categoryId = musicId, model = "Fender Mustang LT25", status = AssetStatus.CHECKED_OUT, location = "Band Room"))
    val a5 = assetDao.upsert(AssetEntity(name = "Wireless Mic 2", labelCode = "SAM-00127", unitNumber = "00127", categoryId = musicId, model = "Sennheiser EW 100", status = AssetStatus.CHECKED_OUT, location = "Stage"))
    val a6 = assetDao.upsert(AssetEntity(name = "Audio Mixer", labelCode = "SAM-00128", unitNumber = "00128", categoryId = musicId, model = "Yamaha MG10XU", status = AssetStatus.CHECKED_OUT, location = "Sound Booth"))
    val a7 = assetDao.upsert(AssetEntity(name = "DSLR Camera", labelCode = "SAM-00129", unitNumber = "00129", categoryId = mediaId, model = "Canon EOS Rebel T7", status = AssetStatus.AVAILABLE, location = "Media Room"))
    val a8 = assetDao.upsert(AssetEntity(name = "Lighting Rig", labelCode = "SAM-00130", unitNumber = "00130", categoryId = mediaId, model = "Chauvet DJ SlimPAR", status = AssetStatus.STORED, location = "Storage Room"))

    // 4. Assignments for active checked-out assets
    assignmentDao.insert(AssignmentEntity(assetId = a1, holderId = h1))
    assignmentDao.insert(AssignmentEntity(assetId = a2, holderId = h1))
    assignmentDao.insert(AssignmentEntity(assetId = a3, holderId = h2))
    assignmentDao.insert(AssignmentEntity(assetId = a4, holderId = h3))
    assignmentDao.insert(AssignmentEntity(assetId = a5, holderId = h3))
    assignmentDao.insert(AssignmentEntity(assetId = a6, holderId = h3))
}
