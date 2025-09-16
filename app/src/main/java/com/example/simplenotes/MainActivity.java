package com.example.simplenotes;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText editTextNote;
    Button buttonAddUpdate;
    ListView listViewNotes;

    NoteDatabase noteDB;
    ArrayList<Note> notesList;
    ArrayAdapter<Note> adapter;

    int editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        editTextNote = findViewById(R.id.editTextNote);
        buttonAddUpdate = findViewById(R.id.buttonAddUpdate);
        listViewNotes = findViewById(R.id.listViewNotes);

        noteDB = new NoteDatabase(this);
        notesList = noteDB.getAllNotes();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, notesList);
        listViewNotes.setAdapter(adapter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        buttonAddUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String noteText = editTextNote.getText().toString().trim();
                if (noteText.isEmpty())
                    return;

                if (editId == -1) {
                    noteDB.addNote(noteText);
                    Toast.makeText(MainActivity.this, "Note Added", Toast.LENGTH_SHORT).show();
                } else {
                    noteDB.updateNote(editId, noteText);
                    Toast.makeText(MainActivity.this, "Note Updated", Toast.LENGTH_SHORT).show();
                    editId = -1;
                    buttonAddUpdate.setText("Add Note");
                }

                editTextNote.setText("");
                loadNotes();
            }
        });

        listViewNotes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Note note = notesList.get(position);
                editId = note.getId();
                editTextNote.setText(note.getTitle());
                buttonAddUpdate.setText("Update Note");
            }
        });

        listViewNotes.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Note note = notesList.get(position);
                noteDB.deleteNote(note.getId());
                Toast.makeText(MainActivity.this, "Note Deleted", Toast.LENGTH_SHORT).show();

                if (editId == note.getId()) {
                    editId = -1;
                    editTextNote.setText("");
                    buttonAddUpdate.setText("Add Note");
                }
                loadNotes();
                return true;
            }
        });
        }
    private void loadNotes() {
        notesList.clear();
        notesList.addAll(noteDB.getAllNotes());
        adapter.notifyDataSetChanged();

    }
    }
