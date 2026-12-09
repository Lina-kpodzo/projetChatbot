package org.ldv.projetchatbott.model.dao

import org.ldv.projetchatbott.model.entity.Role
import org.springframework.data.jpa.repository.JpaRepository

interface RoleDao : JpaRepository<Role, Long>