package com.yash.cocalarm

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.LayoutInflater
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.tabs.TabLayoutMediator
import androidx.viewpager2.widget.ViewPager2
import com.yash.cocalarm.databinding.ActivityMainBinding
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    lateinit var pagerAdapter: AccountsPagerAdapter
    var accounts = mutableListOf<Account>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        loadAccounts()

        pagerAdapter = AccountsPagerAdapter(this, accounts)
        binding.viewPager.adapter = pagerAdapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, pos ->
            tab.text = accounts[pos].name
        }.attach()

        binding.fabAdd.setOnClickListener {
            val pos = binding.viewPager.currentItem
            val frag = supportFragmentManager.fragments.findLast { it.arguments?.getString("id") == accounts[pos].id }
            if (frag is AccountFragment) frag.showAddTimerDialog()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_add_account) {
            showAddAccountDialog()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    fun persistAccounts() {
        val arr = JSONArray()
        for (a in accounts) {
            val o = JSONObject()
            o.put("id", a.id)
            o.put("name", a.name)
            val t = JSONArray()
            for (tt in a.timers) {
                val to = JSONObject()
                to.put("id", tt.id)
                to.put("label", tt.label)
                to.put("triggerAt", tt.triggerAt)
                t.put(to)
            }
            o.put("timers", t)
            arr.put(o)
        }
        getSharedPreferences("accounts", MODE_PRIVATE).edit().putString("list", arr.toString()).apply()
    }

    private fun loadAccounts() {
        val str = getSharedPreferences("accounts", MODE_PRIVATE).getString("list", "[]")
        val arr = JSONArray(str)
        accounts.clear()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val timers = mutableListOf<CoCAlarm>()
            val tarr = o.getJSONArray("timers")
            for (j in 0 until tarr.length()) {
                val to = tarr.getJSONObject(j)
                timers.add(CoCAlarm(to.getString("id"), to.getString("label"), to.getLong("triggerAt")))
            }
            accounts.add(Account(o.getString("id"), o.getString("name"), timers))
        }
        if (accounts.isEmpty()) {
            accounts.add(Account(UUID.randomUUID().toString(), "Main", mutableListOf()))
            accounts.add(Account(UUID.randomUUID().toString(), "Alt", mutableListOf()))
            accounts.add(Account(UUID.randomUUID().toString(), "Rush", mutableListOf()))
            persistAccounts()
        }
    }

    private fun showAddAccountDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_account, null)
        val et = view.findViewById<EditText>(R.id.etAccountName)
        AlertDialog.Builder(this)
            .setTitle("Add Account")
            .setView(view)
            .setPositiveButton("Add") { _, _ ->
                val name = et.text.toString().ifBlank { "Account ${'$'}{accounts.size + 1}" }
                val acc = Account(UUID.randomUUID().toString(), name, mutableListOf())
                accounts.add(acc)
                persistAccounts()
                pagerAdapter.notifyDataSetChanged()
                TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, pos -> tab.text = accounts[pos].name }.attach()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
