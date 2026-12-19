{ pkgs ? import <nixpkgs> {}, withLauncher ? false }:
let
  jdk = pkgs.jdk21_headless;
in pkgs.mkShell {
  packages = [ jdk (pkgs.maven.override { jdk_headless = jdk; }) pkgs.gnumake pkgs.curl ]
    ++ pkgs.lib.optional withLauncher pkgs.prismlauncher;
  JAVA_HOME = "${jdk}";
}
