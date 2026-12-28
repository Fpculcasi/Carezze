package com.fpculcasi.carezze.domain.model

data class Person(
    val id: String,
    val name: String,
    val nickname: String?,
    val createdBy: String,
    val members: Map<String, MemberRole>,
) {
    /** Solo l'OWNER invita e gestisce gli accessi (D-20). */
    fun isOwner(userId: String?): Boolean = userId != null && members[userId] == MemberRole.OWNER
}

enum class MemberRole { OWNER, EDITOR }
