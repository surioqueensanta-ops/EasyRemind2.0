package com.app.easyremind

import com.app.easyremind.ui.viewmodel.ClassFormState
import com.app.easyremind.ui.viewmodel.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ClassIdentityTest {
    @Test fun routeSentinelIsNotUsedAsANewDatabaseId() {
        assertEquals(0L, ClassFormState(id = -1L, isNew = true).toEntity().id)
    }
    @Test fun editRetainsItsExistingDatabaseId() {
        assertEquals(42L, ClassFormState(id = 42L, isNew = false).toEntity().id)
    }
}
