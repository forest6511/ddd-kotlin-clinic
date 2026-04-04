// ArchitectureTest.kt
package com.example.clinic.scheduling

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.Test

class ArchitectureTest {
    @Test
    fun `ドメイン層はアプリケーション層に依存しない`() {
        val classes = ClassFileImporter()
            .importPackages("com.example.clinic")
        val rule = noClasses()
            .that().resideInAPackage(
                "..domain.."
            )
            .should().dependOnClassesThat()
            .resideInAPackage("..application..")
        rule.check(classes)
    }

    @Test
    fun `ドメイン層はインフラ層に依存しない`() {
        val classes = ClassFileImporter()
            .importPackages("com.example.clinic")
        val rule = noClasses()
            .that().resideInAPackage(
                "..domain.."
            )
            .should().dependOnClassesThat()
            .resideInAPackage("..infrastructure..")
        rule.check(classes)
    }
}
