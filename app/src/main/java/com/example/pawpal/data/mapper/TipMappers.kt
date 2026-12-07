package com.example.pawpal.data.mapper

import com.example.pawpal.data.remote.TipDto
import com.example.pawpal.data.local.entity.TipEntity
import com.example.pawpal.domain.model.Tip

fun TipDto.toEntity() = TipEntity(
    id, animal, category, title, text
)

fun TipEntity.toDomain() = Tip(
    id, animal, category, title, text
)
