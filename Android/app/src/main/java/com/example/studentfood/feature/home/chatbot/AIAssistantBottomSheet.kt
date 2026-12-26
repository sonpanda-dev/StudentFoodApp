package com.example.studentfood.feature.home.chatbot

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import com.example.studentfood.core.ui.theme.StudentTheme
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint

/**
 * BottomSheetDialogFragment host mỏng cho trợ lý AI Jetpack Compose.
 */
@AndroidEntryPoint
class AIAssistantBottomSheet : BottomSheetDialogFragment() {

    private val viewModel: AIChatViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            StudentTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.88f)
                ) {
                    AIChatRoute(
                        viewModel = viewModel,
                        onClose = { dismissAllowingStateLoss() },
                        onPlaceClick = { place ->
                            val placeId = place.placeId ?: return@AIChatRoute
                            parentFragmentManager.setFragmentResult(
                                RESULT_OPEN_PLACE,
                                bundleOf(ARG_PLACE_ID to placeId)
                            )
                            dismissAllowingStateLoss()
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val sheetDialog = dialog as? BottomSheetDialog ?: return
        val bottomSheet = sheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            it.layoutParams.height = (resources.displayMetrics.heightPixels * 0.88f).toInt()
            BottomSheetBehavior.from(it).apply {
                state = BottomSheetBehavior.STATE_EXPANDED
                skipCollapsed = true
            }
        }
    }

    companion object {
        const val RESULT_OPEN_PLACE = "KEY_AI_ASSISTANT_OPEN_PLACE"
        const val ARG_PLACE_ID = "place_id"
    }
}
