import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:tumbuh_sikecil_app/core/constants/app_colors.dart';
import 'package:tumbuh_sikecil_app/core/notification/notification_service.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_bloc.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_event.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/bloc/auth_state.dart';
import 'package:tumbuh_sikecil_app/features/auth/presentation/pages/login_page.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/bloc/child_bloc.dart';
import 'package:tumbuh_sikecil_app/features/child/presentation/pages/child_list_page.dart';
import 'package:tumbuh_sikecil_app/features/growth/presentation/bloc/growth_bloc.dart';
import 'package:tumbuh_sikecil_app/features/immunization/presentation/bloc/immunization_bloc.dart';
import 'package:tumbuh_sikecil_app/injection_container.dart' as di;

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await di.initDependency();

  await di.sl<NotificationService>().init();
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MultiBlocProvider(
      providers: [
        BlocProvider<AuthBloc>(
          create: (_) => di.sl<AuthBloc>()..add(CheckAuthStatusEvent()),
        ),

        BlocProvider<ChildBloc>(create: (_) => di.sl<ChildBloc>()),

        BlocProvider<GrowthBloc>(create: (_) => di.sl<GrowthBloc>()),

        BlocProvider<ImmunizationBloc>(
          create: (_) => di.sl<ImmunizationBloc>(),
        ),
      ],
      child: MaterialApp(
        title: 'Tumbuh si Kecil',
        debugShowCheckedModeBanner: false,
        theme: ThemeData(
          useMaterial3: true,
          colorScheme: ColorScheme.fromSeed(seedColor: AppColors.primary),
          textTheme: GoogleFonts.plusJakartaSansTextTheme(),
        ),
        home: BlocBuilder<AuthBloc, AuthState>(
          builder: (context, state) {
            if (state is AuthInitial ||
                (state is AuthLoading && state is! AuthenticatedState)) {
              return const Scaffold(
                backgroundColor: AppColors.background,
                body: Center(
                  child: CircularProgressIndicator(color: AppColors.primary),
                ),
              );
            }

            if (state is AuthenticatedState) {
              return ChildListPage(user: state.user);
            }
            return const LoginPage();
          },
        ),
      ),
    );
  }
}
