    </div> <!-- K?t thúc the Right Content Area t? header -->

    <!-- Bootstrap 5 Bundle JS (bao g?m Popper) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    
    <!-- Script dùng chung tùy ch?nh (tu? ch?n) -->
    <script>
        // X? lý collapse Sidebar khi click Icon Bars ? Navbar (n?u có b? sung mobile view)
        const toggleBtn = document.querySelector('.fa-bars');
        const sidebar = document.getElementById('sidebar');
        const content = document.getElementById('content');
        
        if (toggleBtn) {
            toggleBtn.addEventListener('click', function() {
                sidebar.classList.toggle('active');
            });
        }
        
        // ?óng sidebar khi click ra ngoài (trên mobile)
        document.addEventListener('click', function(event) {
            const isClickInsideSidebar = sidebar.contains(event.target);
            const isClickInsideToggle = toggleBtn.contains(event.target);
            
            if (!isClickInsideSidebar && !isClickInsideToggle && sidebar.classList.contains('active')) {
                sidebar.classList.remove('active');
            }
        });
    </script>
</body>
</html>
