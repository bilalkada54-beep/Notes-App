package com.example.notesapp.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.notesapp.R;
import com.example.notesapp.data.Note;
import com.example.notesapp.data.NoteDao;
import com.example.notesapp.data.NoteDatabase;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NoteEditorActivity extends AppCompatActivity {

    public static final String EXTRA_NOTE = "extra_note";

    private EditText editTextTitle;
    private EditText editTextContent;
    private NoteDatabase database;
    private ExecutorService executorService;
    private Note existingNote;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_editor);

        initializeComponents();
        setupToolbar();
        checkEditMode();
    }

    private void initializeComponents() {
        editTextTitle = findViewById(R.id.edit_text_title);
        editTextContent = findViewById(R.id.edit_text_content);
        database = NoteDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();

        findViewById(R.id.btn_save).setOnClickListener(v -> saveNote());
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("New Note");
        }
    }

    private void checkEditMode() {
        if (getIntent().hasExtra(EXTRA_NOTE)) {
            existingNote = getIntent().getParcelableExtra(EXTRA_NOTE);
            if (existingNote != null) {
                isEditMode = true;
                editTextTitle.setText(existingNote.getTitle());
                editTextContent.setText(existingNote.getContent());
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Edit Note");
                }
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_note_editor, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_save) {
            saveNote();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void saveNote() {
        String title = editTextTitle.getText().toString().trim();
        String content = editTextContent.getText().toString().trim();

        if (title.isEmpty()) {
            editTextTitle.setError("Title is required");
            editTextTitle.requestFocus();
            return;
        }

        if (content.isEmpty()) {
            editTextContent.setError("Content is required");
            editTextContent.requestFocus();
            return;
        }

        if (isEditMode) {
            updateExistingNote(title, content);
        } else {
            createNewNote(title, content);
        }
    }

    private void createNewNote(String title, String content) {
        executorService.execute(() -> {
            Note note = new Note(title, content);
            long id = database.noteDao().insertNote(note);

            runOnUiThread(() -> {
                Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void updateExistingNote(String title, String content) {
        executorService.execute(() -> {
            existingNote.setTitle(title);
            existingNote.setContent(content);
            existingNote.setTimestamp(System.currentTimeMillis());
            database.noteDao().updateNote(existingNote);

            runOnUiThread(() -> {
                Toast.makeText(this, "Note updated", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}