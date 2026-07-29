import 'package:drift/drift.dart';
import 'package:drift/native.dart';
import 'dart:io';
import 'package:path_provider/path_provider.dart';
import 'package:path/path.dart' as p;

import 'tables.dart';
import 'daos/trip_dao.dart';
// Más adelante añadiremos los otros DAOs

part 'database.g.dart';

@DriftDatabase(
  tables: [Trips, Countries, Cities, Places],
  daos: [TripDao], // de momento solo este
)
class AppDatabase extends _$AppDatabase {
  AppDatabase() : super(_openConnection());

  @override
  int get schemaVersion => 1;

  static QueryExecutor _openConnection() {
    return LazyDatabase(() async {
      final dbFolder = await getApplicationDocumentsDirectory();
      final file = File(p.join(dbFolder.path, 'wanderlog.sqlite'));
      return NativeDatabase.createInBackground(file); // mejor que NativeDatabase(file)
    });
  }
}