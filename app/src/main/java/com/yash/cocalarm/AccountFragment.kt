package com.yash.cocalarm

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.UUID
import kotlin.math.max

class AccountFragment : Fragment() {
    private lateinit var rv: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: TimerAdapter
    private var accountId: String? = null
    private var accountIndex: Int = -1

    companion object {
        private const val ARG_POS = "pos"
        private const val ARG_ID = "id"
        fun create(pos: Int, id: String): AccountFragment {
            val f = AccountFragment()
            val b = Bundle()
            b.putInt(ARG_POS, pos)
            b.putString(ARG_ID, id)
            f.arguments = b
            return f
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        accountId = arguments?.getString(ARG_ID)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_account, container, false)
        rv = v.findViewById(R.id.rvTimers)
        tvEmpty = v.findViewById(R.id.tvEmpty)
        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = TimerAdapter(mutableListOf()) { id -> onDeleteTimer(id) }
        rv.adapter = adapter
        refreshList()
        return v
    }

    fun refreshList() {
        val act = activity as MainActivity
        val list = act.accounts.find { it.id == accountId }?.timers ?: mutableListOf()
        adapter.update(list)
        tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    fun showAddTimerDialog() {
        val v = layoutInflater.inflate(R.layout.dialog_add_timer, null)
        val etLabel = v.findViewById<EditText>(R.id.etLabel)
        val etDays = v.findViewById<EditText>(R.id.etDays)
        val etHours = v.findViewById<EditText>(R.id.etHours)
        val etMinutes = v.findViewById<EditText>(R.id.etMinutes)

        val dlg = AlertDialog.Builder(requireContext())
            .setView(v)
            .create()
        v.findViewById<Button>(R.id.btnCancel).setOnClickListener { dlg.dismiss() }
        v.findViewById<Button>(R.id.btnSave).setOnClickListener {
            val label = etLabel.text.toString().ifBlank { "CoC Timer" }
            val d = etDays.text.toString().toLongOrNull() ?: 0L
            val h = etHours.text.toString().toLongOrNull() ?: 0L
            val m = etMinutes.text.toString().toLongOrNull() ?: 0L
            val delayMillis = (d * 24 * 60 + h * 60 + m) * 60 * 1000
            val triggerAt = System.currentTimeMillis() + max(60_000L, delayMillis)
            val id = UUID.randomUUID().toString()
            val alarm = CoCAlarm(id, label, triggerAt)
            val act = activity as MainActivity
            val acc = act.accounts.find { it.id == accountId }
            acc?.timers?.add(alarm)
            act.persistAccounts()
            AlarmScheduler.schedule(requireContext(), alarm)
            refreshList()
            dlg.dismiss()
        }
        dlg.show()
    }

    private fun onDeleteTimer(id: String) {
        val act = activity as MainActivity
        val acc = act.accounts.find { it.id == accountId }
        acc?.timers?.removeAll { it.id == id }
        act.persistAccounts()
        AlarmScheduler.cancel(requireContext(), id)
        refreshList()
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }
}
