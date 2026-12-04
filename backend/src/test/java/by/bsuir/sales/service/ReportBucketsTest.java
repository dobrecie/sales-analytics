package by.bsuir.sales.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReportBucketsTest {

    @Test
    void lastMonthIsCutForFactButKeepsFullBoundsForPlan() {
        List<ReportService.Bucket> buckets = ReportService.buckets(ReportService.ReportType.MONTHLY,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 5));

        assertThat(buckets).hasSize(12);
        ReportService.Bucket december = buckets.getLast();
        assertThat(december.start()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(december.end()).isEqualTo(LocalDate.of(2026, 12, 5));
        assertThat(december.fullStart()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(december.fullEnd()).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    @Test
    void quarterBucketsAlignToCalendarQuarters() {
        List<ReportService.Bucket> buckets = ReportService.buckets(ReportService.ReportType.QUARTERLY,
                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 5, 20));

        assertThat(buckets).extracting(ReportService.Bucket::key).containsExactly("2026-Q1", "2026-Q2");
        assertThat(buckets.getFirst().start()).isEqualTo(LocalDate.of(2026, 2, 10));
        assertThat(buckets.getFirst().fullStart()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(buckets.getLast().fullEnd()).isEqualTo(LocalDate.of(2026, 6, 30));
    }
}
