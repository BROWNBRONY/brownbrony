package com.web.vehiclecloud.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * タイムスタンプと東八区時間変換ユーティリティ
 * 実際の開発において、タイムスタンプと具体的な日付時間の相互変換が必要となるケースが多く、
 * 異なる地域のタイムゾーンの違いを考慮し、本ユーティリティは東八区（Asia/Shanghai）を対象とした時間変換を提供する。
 */
public class TimeUtils {

    /**
     * ミリ秒タイムスタンプを東八区のLocalDateTimeに変換する
     * ミリ秒単位のタイムスタンプを受け取り、東八区に対応するLocalDateTimeオブジェクトに変換する。
     * LocalDateTimeは、タイムゾーンを含まない日付時間を表す。
     *
     * @param timestamp ミリ秒単位のタイムスタンプ
     * @return 東八区のLocalDateTimeオブジェクト
     */
    public static LocalDateTime toLocalDateTime(long timestamp) {
        // Instant.ofEpochMilli(timestamp)：ミリ秒単位のタイムスタンプをInstantオブジェクトに変換
        // ZoneId.of("Asia/Shanghai")：東八区のタイムゾーンIDを取得
        // LocalDateTime.ofInstant()：Instantとタイムゾーンを組み合わせて東八区のLocalDateTimeに変換
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.of("Asia/Shanghai"));
    }

    /**
     * LocalDateTimeをミリ秒タイムスタンプに変換する
     * LocalDateTimeオブジェクトを受け取り、対応するミリ秒単位のタイムスタンプに変換する。
     *
     * @param dateTime 変換対象のLocalDateTimeオブジェクト
     * @return 対応するミリ秒タイムスタンプ
     */
    public static long toTimestamp(LocalDateTime dateTime) {
        // dateTime.atZone(ZoneId.of("Asia/Shanghai"))：LocalDateTimeを東八区のZonedDateTimeに変換
        // toInstant()：ZonedDateTimeをInstantオブジェクトに変換
        // toEpochMilli()：Instantをミリ秒タイムスタンプに変換
        return dateTime.atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli();
    }
}