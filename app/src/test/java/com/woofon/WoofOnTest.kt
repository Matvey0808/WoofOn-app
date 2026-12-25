package com.woofon

import com.woofon.ui.pages.home.HomeViewModel
import org.junit.Test
import org.junit.Assert.assertEquals


class WoofOnTest {
    private lateinit var viewModel: HomeViewModel

    @Test
    fun cleanField() {
        val result = viewModel.cleanField()
        assertEquals(result, "")
    }
}