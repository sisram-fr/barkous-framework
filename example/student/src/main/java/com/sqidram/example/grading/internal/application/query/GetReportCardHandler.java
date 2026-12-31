// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.NotFoundException;
import com.sqidram.example.course.CourseCatalog;
import com.sqidram.example.course.CourseCatalog.CourseSummary;
import com.sqidram.example.grading.domain.aggregate.GradeSheet;
import com.sqidram.example.grading.domain.repository.GradeSheetRepository;
import com.sqidram.example.grading.domain.service.ReportCardCalculationService;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.grading.domain.valueobject.CourseWeight;
import com.sqidram.example.grading.domain.valueobject.Grade;
import com.sqidram.example.grading.domain.valueobject.ReportCard;
import com.sqidram.example.grading.domain.valueobject.Term;
import com.sqidram.example.grading.internal.application.port.StudentRoster;
import com.sqidram.example.grading.internal.application.response.ReportCardView;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Use case: get a report card. It gathers the grade sheet, the name of the student (from the {@link
 * StudentRoster}) and the courses (from the {@link CourseCatalog} of the course module), lets the
 * {@link ReportCardCalculationService} domain service compute, then builds the view.
 */
@Service
class GetReportCardHandler implements QueryHandler<GetReportCardQuery, ReportCardView> {

    private final GradeSheetRepository sheets;
    private final StudentRoster students;
    private final CourseCatalog courses;
    private final ReportCardCalculationService calculator;

    GetReportCardHandler(
            GradeSheetRepository sheets,
            StudentRoster students,
            CourseCatalog courses,
            ReportCardCalculationService calculator) {
        this.sheets = sheets;
        this.students = students;
        this.courses = courses;
        this.calculator = calculator;
    }

    @Override
    public ReportCardView handle(GetReportCardQuery query) throws DomainException {
        StudentId studentId = new StudentId(query.studentId());
        Term term = Term.of(query.term());
        String studentName =
                students.nameOf(studentId)
                        .orElseThrow(() -> NotFoundException.of("Student", studentId));
        GradeSheet sheet =
                sheets.find(studentId, term)
                        .orElseThrow(() -> NotFoundException.of("Report card", term));

        List<Long> courseIds =
                sheet.gradesByCourse().keySet().stream().map(CourseId::value).toList();
        Map<Long, CourseSummary> catalog =
                courses.findAll(courseIds).stream()
                        .collect(Collectors.toMap(CourseSummary::id, Function.identity()));
        List<CourseWeight> weights =
                catalog.values().stream()
                        .map(course ->
                                new CourseWeight(new CourseId(course.id()), course.credits()))
                        .toList();

        ReportCard card = calculator.calculate(sheet, weights);
        return toView(studentId, studentName, card, catalog);
    }

    private static ReportCardView toView(
            StudentId studentId,
            String studentName,
            ReportCard card,
            Map<Long, CourseSummary> catalog) {
        List<ReportCardView.Line> lines =
                card.lines().stream()
                        .map(line -> {
                            CourseSummary course = catalog.get(line.course().value());
                            return new ReportCardView.Line(
                                    course.id(),
                                    course.code(),
                                    course.title(),
                                    line.credits(),
                                    line.grades().stream().map(Grade::value).toList(),
                                    line.average(),
                                    line.passed());
                        })
                        .toList();
        return new ReportCardView(
                studentId.value(),
                studentName,
                card.term().toString(),
                lines,
                card.average(),
                card.mention().name(),
                card.earnedCredits(),
                card.totalCredits());
    }
}
