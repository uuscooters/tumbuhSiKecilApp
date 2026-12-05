import 'package:equatable/equatable.dart';

class ChildEntity extends Equatable {
  final String id;
  final String userId;
  final String name;
  final String gender;
  final DateTime dateOfBirth;
  final int ageInMonths;
  final String? photoUrl;

  const ChildEntity({
    required this.id,
    required this.userId,
    required this.name,
    required this.gender,
    required this.dateOfBirth,
    required this.ageInMonths,
    this.photoUrl,
  });

  @override
  List<Object?> get props => [id, userId, name, gender, dateOfBirth];
}
