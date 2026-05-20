import 'package:flutter/material.dart';

class PrimaryButton extends StatelessWidget {
  final String label;
  final VoidCallback? onPressed;
  final bool loading;

  const PrimaryButton({
    super.key,
    required this.label,
    this.onPressed,
    this.loading = false,
  });

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: double.infinity,
      child: ElevatedButton(
        onPressed: loading ? null : onPressed,
        child: loading
            ? const Padding(
                padding: EdgeInsets.all(8.0),
                child: SizedBox(
                    height: 20,
                    width: 20,
                    child: CircularProgressIndicator(strokeWidth: 2)),
              )
            : Padding(
                padding: const EdgeInsets.symmetric(vertical: 12),
                child: Text(label,
                    style: const TextStyle(fontWeight: FontWeight.w700)),
              ),
      ),
    );
  }
}
