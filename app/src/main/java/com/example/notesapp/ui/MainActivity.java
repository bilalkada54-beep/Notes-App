package com.example.notesapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.notesapp.R;
import com.example.notesapp.data.Note;
import com.example.notesapp.data.NoteDao;
import com.example.notesapp.data.NoteDatabase;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements NotesAdapter.OnNoteClickListener {

    private RecyclerView recyclerView;
    private NotesAdapter adapter;
    private NoteDatabase database;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeComponents();
        setupRecyclerView();
        setupFab();
        loadNotes();
    }

    private void initializeComponents() {
        database = NoteDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();
        recyclerView = findViewById(R.id.recycler_view);
    }

    private void setupRecyclerView() {
        adapter = new NotesAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.fab_add_note);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
            startActivity(intent);
        });
    }

    private void loadNotes() {
        executorService.execute(() -> {
            NoteDao noteDao = database.noteDao();
            List<Note> notes = noteDao.getAllNotes();

            runOnUiThread(() -> {
                adapter.setNotes(notes);
                if (notes.isEmpty()) {
                    Toast.makeText(this, "No notes yet. Tap + to create one!", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(this, NoteEditorActivity.class);
        intent.putExtra(NoteEditorActivity.EXTRA_NOTE, note);
        startActivity(intent);
    }

    @Override
    public void onNoteLongClick(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete \"" + note.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> deleteNote(note))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteNote(Note note) {
        executorService.execute(() -> {
            database.noteDao().deleteNote(note);
            loadNotes();

            runOnUiThread(() ->
                    Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show()
            );
        });
    }
}