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
