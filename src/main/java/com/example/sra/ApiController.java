package com.example.sra;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private DataStore store;

    /* ---------- STUDENT ---------- */

    @PostMapping("/students")
    public Student createStudent(@RequestBody Student s) {
        s.id = store.studentSeq.incrementAndGet();
        store.students.put(s.id, s);
        return s;
    }

    @GetMapping("/students/{id}")
    public Student getStudent(@PathVariable long id) {
        Student s = store.students.get(id);
        if (s == null)
            throw new RuntimeException("Student not found");
        return s;
    }

    /* ---------- FACULTY ---------- */

    @PostMapping("/faculty")
    public Faculty createFaculty(@RequestBody Faculty f) {
        f.id = store.facultySeq.incrementAndGet();
        store.faculty.put(f.id, f);
        return f;
    }

    /* ---------- COURSE ---------- */

    @PostMapping("/courses")
    public Course createCourse(@RequestBody Course c) {
        if (!store.faculty.containsKey(c.facultyId))
            throw new RuntimeException("Faculty not found");

        c.id = store.courseSeq.incrementAndGet();
        store.courses.put(c.id, c);
        return c;
    }

    /* ---------- ENROLLMENT ---------- */

    @PostMapping("/enrollments")
    public Enrollment enrollStudent(@RequestBody Enrollment e) {
        if (!store.students.containsKey(e.studentId))
            throw new RuntimeException("Student not found");

        if (!store.courses.containsKey(e.courseId))
            throw new RuntimeException("Course not found");

        e.id = store.enrollSeq.incrementAndGet();
        e.status = "ENROLLED";
        store.enrollments.put(e.id, e);
        return e;
    }

    /* ---------- MARKS ---------- */

    @PostMapping("/marks")
    public MarksEntry enterMarks(@RequestBody MarksEntry m) {
        m.id = store.marksSeq.incrementAndGet();
        m.total = m.internalMarks + m.externalMarks;
        m.pass = m.total >= 40;

        if (m.total >= 90) m.grade = "A";
        else if (m.total >= 75) m.grade = "B";
        else if (m.total >= 60) m.grade = "C";
        else if (m.total >= 40) m.grade = "D";
        else m.grade = "F";

        store.marks.put(m.id, m);
        return m;
    }

    /* ---------- RESULT ANALYSIS ---------- */

    @GetMapping("/analysis/student/{id}")
    public List<MarksEntry> studentResult(
            @PathVariable long id,
            @RequestParam int semester) {

        return store.marks.values().stream()
                .filter(m -> m.studentId == id && m.semester == semester)
                .collect(Collectors.toList());
    }

    @GetMapping("/analysis/semester/{sem}/toppers")
    public List<MarksEntry> semesterToppers(@PathVariable int sem) {

        return store.marks.values().stream()
                .filter(m -> m.semester == sem)
                .sorted((a, b) -> b.total - a.total)
                .limit(3)
                .collect(Collectors.toList());
    }
}
