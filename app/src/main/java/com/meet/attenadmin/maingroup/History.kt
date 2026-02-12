package com.meet.attenadmin.maingroup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.databinding.FragmentHistoryBinding
import kotlinx.coroutines.launch


class History : Fragment() {

    private lateinit var binding:FragmentHistoryBinding
    private var offset = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHistoryBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //CODE LOGIC
        offset = 0
        binding.recyclerView.layoutManager = LinearLayoutManager(requireActivity(),LinearLayoutManager.VERTICAL,false)

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
//                val lastVisibleItem = (layoutManager.findViewByPosition(layoutManager.findLastVisibleItemPosition()))?.isVisibleOnScreen()
                val lastVisibleItemPos = layoutManager.findLastVisibleItemPosition()
                val totalItemCount = layoutManager.itemCount

                if (lastVisibleItemPos == totalItemCount - 1  && recyclerView.canScrollVertically(1)) {
                    // Load next page of data
                    if(offset == -1){
                        return
                    }
                    if(offset>10){
                        binding.btmLine.visibility = View.GONE
                    }
                    lifecycleScope.launch {
                        val res = AppDB.getInstance(requireActivity().applicationContext).historyDAO()
                                .getTransactions(offset)
                        if(res.isEmpty()){
                            offset = -1
                            binding.btmLine.visibility = View.GONE
                            return@launch
                        }
                        offset += res.size
                        adapter.addData(res)
                    }
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        offset = 0
        setData()
    }

    lateinit var adapter:HistoryAdapter
    private fun setData(){

        lifecycleScope.launch {
            val res = AppDB.getInstance(requireActivity().applicationContext).historyDAO().getTransactions(offset)
            offset+=res.size
            adapter = HistoryAdapter( ArrayList(res), requireActivity() )
            binding.recyclerView.adapter = adapter
            binding.other.visibility = if(adapter.itemCount == 0) View.VISIBLE else View.GONE
            binding.btmLine.visibility = if(adapter.itemCount != 0) View.VISIBLE else View.GONE
        }

    }

}