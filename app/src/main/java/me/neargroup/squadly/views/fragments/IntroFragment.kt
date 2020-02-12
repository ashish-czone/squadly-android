package me.neargroup.squadly.views.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.AppConstants.PAGE


class IntroFragment : BaseFragment() {

    private var currentPageNo = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.apply {
            currentPageNo = getInt(PAGE)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val layout = when (currentPageNo) {
            1 -> R.layout.fragment_intro1
            2 -> R.layout.fragment_intro2
            else -> R.layout.fragment_intro3
        }
        return inflater.inflate(layout, container, false)
    }


    companion object {
        @JvmStatic
        fun newInstance(pageNo: Int) =
            IntroFragment().apply {
                arguments = Bundle().apply {
                    putInt(PAGE, pageNo)
                }
            }
    }
}
