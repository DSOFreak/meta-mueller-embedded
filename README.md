# meta-mueller-embedded

Yocto Project / OpenEmbedded layer by Mueller Embedded.

## Compatibility

| Branch    | Yocto release        | Upstream support |
|-----------|----------------------|------------------|
| `wrynose` | 6.0 "Wrynose" (LTS)  | until April 2030 |

The only layer dependency is `meta` from
[openembedded-core](https://git.openembedded.org/openembedded-core), branch `wrynose`,
used with BitBake branch `2.18`.

## Contents

| Recipe                   | Purpose                                      |
|--------------------------|----------------------------------------------|
| `mueller-embedded-image` | Minimal bootable image with `hello-mueller`  |
| `hello-mueller`          | Example C application, a template for recipes |
| `unkernel-html`          | A Yocto image that boots in the browser, as one HTML file |
| `mueller-embedded-wasm-image` | The small image that `unkernel-html` embeds |
| `mueller-embedded-dom-image` | The same with programs that draw into the page, see [IO-DOM](#io-dom-linux-draws-into-the-page) |
| `linux-unkernel`         | [unkernel](https://github.com/pithings/unkernel): Linux compiled to WebAssembly |
| `unkernel-llvm-native`   | clang and patched `wasm-ld` for `linux-unkernel` |
| `binaryen-native`        | `wasm-opt` for `linux-unkernel`               |
| `zig-bin-native`         | Zig release binary for `linux-unkernel`       |
| `esbuild-native`         | JavaScript bundler for `unkernel-html`        |

## Usage

### With kas and Podman

The build runs in the official kas container, so the host only needs Podman and
the [`kas-container`](https://github.com/siemens/kas/blob/master/kas-container) script:

    git clone git@github.com:DSOFreak/meta-mueller-embedded.git
    cd meta-mueller-embedded
    export KAS_CONTAINER_ENGINE=podman
    kas-container build kas/qemuarm64.yml
    kas-container shell kas/qemuarm64.yml -c "runqemu qemuarm64 nographic slirp snapshot"

Log in as `root` without a password. With `snapshot`, changes are lost on exit. The QEMU configuration enables this for development
only; do not copy `EXTRA_IMAGE_FEATURES` into a production configuration.

To speed up the build with the public Yocto Project sstate cache, add the overlay:

    kas-container build kas/qemuarm64.yml:kas/sstate-mirror.yml

### Linux in the browser

Try it: <https://dsofreak.github.io/meta-mueller-embedded/>

    kas-container build kas/unkernel.yml:kas/sstate-mirror.yml

The first build compiles LLVM. The result is one file:

    build/tmp/deploy/images/qemuarm64/mueller-embedded-wasm-image.html

Open it in Chrome or Edge 137, Firefox 153, Safari 27, or newer. It needs no
server and no network: the Wasm kernel, the root file system and a terminal are
inside. The aarch64 programs of the image run unchanged on the CPU emulator in
the kernel. The guest has no network. Its disk keeps changes over a `reboot` in
Linux, until the page is closed or reloaded.

`.github/workflows/demo.yml` builds the page and deploys it to GitHub Pages.

Set these in `local.conf` to change it:

| Variable               | Default                       | Meaning                         |
|------------------------|-------------------------------|---------------------------------|
| `UNKERNEL_HTML_IMAGE`  | `mueller-embedded-wasm-image` | Image to embed, needs `ext4`    |
| `UNKERNEL_HTML_MEMORY` | `256`                         | Memory of the guest in MiB      |
| `UNKERNEL_HTML_HINT`   | `dom-hello`                   | Command an empty IO-DOM suggests |
| `UNKERNEL_VARIANTS`    | `up smp`                      | Kernels to build; the page uses `up` |

The kernels are deployed beside it: `unkernel.wasm`, `unkernel-smp.wasm` for
several CPUs, and `unkernel64*.wasm` with 64-bit memory. They are plain kernels
without the initramfs that upstream bundles into its own `unkernel.wasm`.

### IO-DOM: Linux draws into the page

The page shows a terminal on the left and the IO-DOM on the right, with a splitter
between them. The image brings a calculator, a status window, and a snow globe that
is a device in `/sys/class/snowglobe`; the login message lists the commands.

With the overlay `kas/io-dom.yml` the kernel has `/dev/dom`, and the page a second
half beside the terminal in which programs open windows:

    exec 3<>/dev/dom; echo 'add h h1' >&3; echo 'text h Hello' >&3

The drivers and programs are git repositories in one directory of the build
machine. They are not published, so all of this is off by default. Mount the
directory into the container as `/dom`:

    kas-container --runtime-args "-v /path/to/dom:/dom:ro" \
        build kas/io-dom.yml:kas/sstate-mirror.yml

The result is `mueller-embedded-dom-image.html` in the same place as above.

| Variable           | Default | Meaning                                          |
|--------------------|---------|--------------------------------------------------|
| `IO_DOM`           | `0`     | `/dev/dom` in the kernel, its windows in the page |
| `IO_DOM_SNOWGLOBE` | `0`     | The snow globe, driver and scene; needs `IO_DOM` |
| `DOM_APPS_DIR`     | `/dom`  | Directory of the repositories                    |

The revisions of `linux-domio` and `dom-snowglobe` are in
`recipes-dom/io-dom.inc`. A program is a recipe of a few lines that includes
`recipes-dom/dom-app.inc`, like `recipes-dom/dom-hello`; add its name to
`DOM_PROGRAMS` in `mueller-embedded-dom-image`:

| Recipe           | Purpose                                                        |
|------------------|----------------------------------------------------------------|
| `dom-hello`      | The smallest example, a shell script                           |
| `dom-calculator` | Calculator, calculates in Linux (Lua)                          |
| `dom-status`     | CPU, memory, disk, processes, reboot and power-off (C)         |
| `dom-snowglobe`  | Command `snowglobe` and init script; needs `IO_DOM_SNOWGLOBE`  |

### In an existing build

    bitbake-layers add-layer /path/to/meta-mueller-embedded
    bitbake mueller-embedded-image

## Contributing

Send patches as pull requests against the `wrynose` branch:
<https://github.com/DSOFreak/meta-mueller-embedded>

Maintainer: Lucien Müller ([@DSOFreak](https://github.com/DSOFreak))

## License

MIT, see [COPYING.MIT](COPYING.MIT). Software built by the recipes is covered by
the license stated in each recipe.
