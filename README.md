# meta-mueller-embedded

Distro layer of Mueller Embedded for experiments with the Yocto Project. It has
the distro `mueller-embedded`, the kas build, and the experiments as images. Not
for products: root logs in without a password.

| Experiment    | Result                         |                                 |
|---------------|--------------------------------|---------------------------------|
| `helloworld`  | `helloworld-unkernel.html`     | The smallest: a shell and a C program |
| `snowglobe26` | `snowglobe26-unkernel.html`    | Linux draws into the web page: a snow globe as a device in `/sys/class`, and programs with windows |

Both are a Linux system in one HTML file. Try them:
<https://dsofreak.github.io/meta-mueller-embedded/>

## Layers

| Layer | Purpose |
|-------|---------|
| [meta-unkernel](https://github.com/DSOFreak/meta-unkernel) | BSP: machine `unkernel`, the Linux kernel as WebAssembly, HTML images |
| `meta` of [openembedded-core](https://git.openembedded.org/openembedded-core), `meta-poky` of [meta-yocto](https://git.yoctoproject.org/meta-yocto) | The distro is based on Poky |

The branch is `wrynose` for all: Yocto 6.0 (LTS, until April 2030), with BitBake
branch `2.18`.

## Build

The build runs in the official kas container, so the host only needs Podman and
the [`kas-container`](https://github.com/siemens/kas/blob/master/kas-container) script:

    git clone https://github.com/DSOFreak/meta-mueller-embedded.git
    cd meta-mueller-embedded
    export KAS_CONTAINER_ENGINE=podman
    kas-container build kas/unkernel.yml:kas/sstate-mirror.yml

The first build compiles LLVM. The HTML files are in
`build/tmp/deploy/images/unkernel/`. Open them in Chrome or Edge 137, Firefox 153,
Safari 27, or newer; they need no server and no network.

| File                     | Purpose                                             |
|--------------------------|-----------------------------------------------------|
| `kas/unkernel.yml`       | Both experiments as HTML files                      |
| `kas/qemuarm64.yml`      | `helloworld` on a conventional kernel               |
| `kas/layers.yml`         | Layers and their revisions, included by the above   |
| `kas/sstate-mirror.yml`  | Optional: prebuilt objects from the Yocto Project   |
| `kas/rm-work.yml`        | Optional: delete work directories, saves disk space |

To run `helloworld` in QEMU:

    kas-container build kas/qemuarm64.yml:kas/sstate-mirror.yml
    kas-container shell kas/qemuarm64.yml:kas/sstate-mirror.yml \
        -c "runqemu qemuarm64 nographic slirp snapshot"

`.github/workflows/demo.yml` builds the HTML files and deploys them to GitHub Pages.

## snowglobe26

The page shows a terminal on the left and the IO-DOM on the right, with a splitter
between them. The login message lists the commands.

| Repository | Contents |
|------------|----------|
| [linux-domio](https://github.com/DSOFreak/linux-domio) | `/dev/dom`: each `open()` is a window in the page |
| [dom-snowglobe](https://github.com/DSOFreak/dom-snowglobe) | The snow globe: driver, scene, command `snowglobe` |
| [dom-calculator](https://github.com/DSOFreak/dom-calculator) | A calculator in Lua |
| [dom-status](https://github.com/DSOFreak/dom-status) | CPU, memory, disk, processes, in C |

A window needs no program, only a shell:

    exec 3<>/dev/dom; echo 'add h h1' >&3; echo 'text h Hello' >&3

The recipes are in `recipes-dom/`; `dom-sources.inc` has the revisions of all four.
A bbappend adds the drivers to the kernel of meta-unkernel, and the recipes
`domio-page-native` and `snowglobe-page-native` add their page side.

## A new experiment

1. A program: a recipe like `recipes-example/hello-mueller`, or for a window one
   of a few lines like `recipes-dom/dom-hello`.
2. An image in `recipes-core/images/` that requires `browser-image.inc`, like
   `helloworld`.
3. Its name in the `target` list of `kas/unkernel.yml`, in
   `.github/workflows/demo.yml` and in `site/index.html`.

## Contributing

Send patches as pull requests against the `wrynose` branch:
<https://github.com/DSOFreak/meta-mueller-embedded>

Maintainer: Lucien Müller ([@DSOFreak](https://github.com/DSOFreak))

## License

MIT, see [COPYING.MIT](COPYING.MIT). Software built by the recipes is covered by
the license stated in each recipe.
